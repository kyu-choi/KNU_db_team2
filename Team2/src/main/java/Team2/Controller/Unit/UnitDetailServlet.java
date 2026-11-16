package Team2.Controller.Unit;

import java.io.IOException;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DUnitDTO;
import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/unit/detail")
public final class UnitDetailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String DETAIL_VIEW = "/WEB-INF/views/Unit/detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long unitId = parsePositiveId(request.getParameter("unitId"));
        if (unitId == null) {
            redirectToInvalidRequest(request, response);
            return;
        }

        Long userId = SessionManager.getUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/Error/Auth");
            return;
        }

        try {
            WebAppContainer container = getWebAppContainer();
            Optional<DUnitDTO> unit = container.getUnitService().findUnitById(unitId);
            if (unit.isEmpty()) {
                redirectToInvalidRequest(request, response);
                return;
            }

            Optional<DMembershipDTO> membership = container.getMembershipService()
                    .getMembershipByUserIdAndUnitId(userId, unitId);
            boolean isMember = membership.isPresent()
                    && "ACTIVE".equals(membership.get().getMemberStatus());
            boolean isAdmin = isMember
                    && "ADMIN".equals(membership.get().getMemberRole());

            request.setAttribute("unit", unit.get());
            request.setAttribute("isMember", Boolean.valueOf(isMember));
            request.setAttribute("isAdmin", Boolean.valueOf(isAdmin));
            request.getRequestDispatcher(DETAIL_VIEW).forward(request, response);
        } catch (Exception exception) {
            getServletContext().log("Unit 상세 조회 중 오류가 발생했습니다.", exception);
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
        response.sendRedirect(request.getContextPath() + "/Error/Invalid");
    }
}
