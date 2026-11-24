package Team2.Controller.Unit;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DUnitDTO;
import Team2.DTO.DUserDTO;
import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/unit/members")
public final class UnitMembersServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String MEMBERS_VIEW = "/WEB-INF/views/Unit/members.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long unitId = parsePositiveId(request.getParameter("unitId"));
        if (unitId == null) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
            return;
        }

        Long userId = SessionManager.getUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/error/auth");
            return;
        }

        try {
            WebAppContainer container = getWebAppContainer();
            Optional<DUnitDTO> unit = container.getUnitService().findUnitById(unitId.longValue());
            if (unit.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/error/invalid");
                return;
            }

            List<DMembershipDTO> memberships = container.getMembershipService()
                    .listActiveMembershipsByUnitId(userId.longValue(), unitId.longValue());
            Map<Long, String> memberNames = new LinkedHashMap<>();
            boolean isAdmin = false;
            for (DMembershipDTO membership : memberships) {
                Optional<DUserDTO> member = container.getUserService().findLoginUser(membership.getUserId());
                memberNames.put(Long.valueOf(membership.getUserId()),
                        member.map(DUserDTO::getName).orElse("알 수 없는 사용자"));
                if (membership.getUserId() == userId.longValue()
                        && "ADMIN".equals(membership.getMemberRole())) {
                    isAdmin = true;
                }
            }

            request.setAttribute("unit", unit.get());
            request.setAttribute("memberships", memberships);
            request.setAttribute("memberNames", memberNames);
            request.setAttribute("currentUserId", userId);
            request.setAttribute("isAdmin", Boolean.valueOf(isAdmin));
            request.setAttribute("errorMessage", resolveErrorMessage(request.getParameter("error")));
            request.getRequestDispatcher(MEMBERS_VIEW).forward(request, response);
        } catch (SecurityException exception) {
            response.sendRedirect(request.getContextPath() + "/error/permission");
        } catch (Exception exception) {
            getServletContext().log("Unit 회원 목록 조회 중 오류가 발생했습니다.", exception);
            throw new ServletException("Unit 회원 목록을 조회할 수 없습니다.", exception);
        }
    }

    private String resolveErrorMessage(String errorCode) {
        if ("last-admin".equals(errorCode)) {
            return "마지막 ACTIVE ADMIN은 탈퇴할 수 없습니다.";
        }
        if ("leave-denied".equals(errorCode)) {
            return "현재 상태에서는 Unit을 탈퇴할 수 없습니다.";
        }
        if ("kick-denied".equals(errorCode)) {
            return "해당 회원을 강퇴할 수 없습니다.";
        }
        if ("operation".equals(errorCode)) {
            return "회원 상태 변경을 처리할 수 없습니다. 잠시 후 다시 시도해 주세요.";
        }
        return null;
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
}
