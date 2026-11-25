package Team2.Controller.Unit;

import java.io.IOException;

import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/unit/delete")
public final class UnitDeleteServlet extends HttpServlet {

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
            container.getUnitService().closeUnit(userId.longValue(), unitId.longValue());
            response.sendRedirect(request.getContextPath() + "/unit/list");
        } catch (SecurityException exception) {
            response.sendRedirect(request.getContextPath() + "/error/permission");
        } catch (IllegalStateException exception) {
            redirectToDetailWithError(request, response, unitId, exception.getMessage());
        } catch (Exception exception) {
            getServletContext().log("Unit 삭제 중 오류가 발생했습니다.", exception);
            response.sendRedirect(request.getContextPath()
                    + "/unit/detail?unitId=" + unitId + "&error=close-failed");
        }
    }

    private void redirectToDetailWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            Long unitId,
            String message) throws IOException {
        String errorCode;
        if ("진행 중인 대여가 있어 Unit을 삭제할 수 없습니다.".equals(message)) {
            errorCode = "active-loan";
        } else if ("유효한 예약이 있어 Unit을 삭제할 수 없습니다.".equals(message)) {
            errorCode = "valid-reservation";
        } else {
            errorCode = "close-failed";
        }
        response.sendRedirect(request.getContextPath()
                + "/unit/detail?unitId=" + unitId + "&error=" + errorCode);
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
