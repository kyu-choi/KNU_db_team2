package Team2.Controller.Unit;

import java.io.IOException;

import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/unit/leave")
public final class UnitLeaveServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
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

        WebAppContainer container = getWebAppContainer();
        try {
            container.getMembershipService().leaveUnit(userId.longValue(), unitId.longValue());
            response.sendRedirect(request.getContextPath() + "/unit/detail?unitId=" + unitId);
        } catch (IllegalStateException exception) {
            String errorCode = "마지막 ACTIVE ADMIN은 탈퇴할 수 없습니다.".equals(exception.getMessage())
                    ? "last-admin" : "leave-denied";
            redirectToMembers(request, response, unitId, errorCode);
        } catch (Exception exception) {
            getServletContext().log("Unit 탈퇴 중 오류가 발생했습니다.", exception);
            redirectToMembers(request, response, unitId, "operation");
        }
    }

    private void redirectToMembers(
            HttpServletRequest request, HttpServletResponse response, Long unitId, String errorCode)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/unit/members?unitId="
                + unitId + "&error=" + errorCode);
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
