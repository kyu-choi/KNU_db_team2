package Team2.Controller.Unit;

import java.io.IOException;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DUnitDTO;
import Team2.Exception.DuplicateMembershipException;
import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/unit/join")
public final class UnitJoinServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String DETAIL_VIEW = "/WEB-INF/views/Unit/detail.jsp";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long unitId = parsePositiveId(request.getParameter("unitId"));
        if (unitId == null) {
            redirectToInvalidRequest(request, response);
            return;
        }

        Long userId = SessionManager.getUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/error/auth");
            return;
        }

        WebAppContainer container = getWebAppContainer();
        try {
            container.getMembershipService().joinUnit(
                    userId.longValue(), unitId.longValue(), request.getParameter("inviteCode"));
            response.sendRedirect(request.getContextPath() + "/unit/detail?unitId=" + unitId);
        } catch (SecurityException exception) {
            forwardDetailWithError(request, response, container, userId, unitId,
                    "초대코드가 일치하지 않습니다.");
        } catch (DuplicateMembershipException exception) {
            forwardDetailWithError(request, response, container, userId, unitId,
                    "이미 참여 중인 Unit입니다.");
        } catch (IllegalStateException exception) {
            handleStateError(request, response, container, userId, unitId, exception);
        } catch (Exception exception) {
            getServletContext().log("Unit 참여 중 오류가 발생했습니다.", exception);
            forwardDetailWithError(request, response, container, userId, unitId,
                    "Unit 참여를 처리할 수 없습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    private void handleStateError(
            HttpServletRequest request,
            HttpServletResponse response,
            WebAppContainer container,
            Long userId,
            Long unitId,
            IllegalStateException exception) throws ServletException, IOException {
        String message = exception.getMessage();
        if ("존재하지 않는 관리 유닛입니다.".equals(message)) {
            redirectToInvalidRequest(request, response);
            return;
        }

        String safeMessage = "이미 참여 중인 유닛입니다.".equals(message)
                ? "이미 참여 중인 Unit입니다."
                : "현재 상태에서는 이 Unit에 참여할 수 없습니다.";
        forwardDetailWithError(request, response, container, userId, unitId, safeMessage);
    }

    private void forwardDetailWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            WebAppContainer container,
            Long userId,
            Long unitId,
            String errorMessage) throws ServletException, IOException {
        try {
            Optional<DUnitDTO> unit = container.getUnitService().findUnitById(unitId.longValue());
            if (unit.isEmpty()) {
                redirectToInvalidRequest(request, response);
                return;
            }

            Optional<DMembershipDTO> membership = container.getMembershipService()
                    .getMembershipByUserIdAndUnitId(userId.longValue(), unitId.longValue());
            boolean isMember = membership.isPresent()
                    && "ACTIVE".equals(membership.get().getMemberStatus());
            boolean isAdmin = isMember
                    && "ADMIN".equals(membership.get().getMemberRole());

            request.setAttribute("unit", unit.get());
            request.setAttribute("isMember", Boolean.valueOf(isMember));
            request.setAttribute("isAdmin", Boolean.valueOf(isAdmin));
            request.setAttribute("errorMessage", errorMessage);
            request.getRequestDispatcher(DETAIL_VIEW).forward(request, response);
        } catch (Exception exception) {
            getServletContext().log("Unit 참여 오류 화면을 준비하지 못했습니다.", exception);
            throw new ServletException("Unit 상세 정보를 조회할 수 없습니다.", exception);
        }
    }

    private Long parsePositiveId(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            long id = Long.parseLong(value.trim());
            return id > 0 ? Long.valueOf(id) : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private WebAppContainer getWebAppContainer() throws ServletException {
        Object attribute = getServletContext().getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
        if (attribute instanceof WebAppContainer container) {
            return container;
        }
        throw new ServletException("웹 애플리케이션 초기화가 완료되지 않았습니다.");
    }

    private void redirectToInvalidRequest(
            HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/error/invalid");
    }
}
