package Team2.Controller.Resource;

import java.io.IOException;

import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/resource/delete")
public final class ResourceDeleteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long unitId = parsePositiveId(request.getParameter("unitId"));
        Long resourceId = parsePositiveId(request.getParameter("resourceId"));
        Long userId = SessionManager.getUserId(request);

        if (unitId == null || resourceId == null) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
            return;
        }
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/error/auth");
            return;
        }

        try {
            getWebAppContainer().getResourceService().deleteResource(userId, unitId, resourceId);
            response.sendRedirect(request.getContextPath() + "/resource/list?unitId=" + unitId);
        } catch (SecurityException exception) {
            response.sendRedirect(request.getContextPath() + "/error/permission");
        } catch (IllegalArgumentException exception) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
        } catch (IllegalStateException exception) {
            response.sendRedirect(request.getContextPath() + "/resource/list?unitId=" + unitId
                    + "&error=" + resolveErrorCode(exception.getMessage()));
        } catch (Exception exception) {
            getServletContext().log("Resource 삭제 중 오류가 발생했습니다.", exception);
            response.sendRedirect(request.getContextPath() + "/resource/list?unitId=" + unitId
                    + "&error=delete-failed");
        }
    }

    private String resolveErrorCode(String message) {
        if ("진행 중인 대여가 있어 Resource를 삭제할 수 없습니다.".equals(message)) {
            return "active-loan";
        }
        if ("유효한 예약이 있어 Resource를 삭제할 수 없습니다.".equals(message)) {
            return "valid-reservation";
        }
        if ("이미 삭제된 Resource입니다.".equals(message)) {
            return "already-unavailable";
        }
        return "delete-failed";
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
