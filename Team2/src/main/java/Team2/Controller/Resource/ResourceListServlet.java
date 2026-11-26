package Team2.Controller.Resource;

import java.io.IOException;
import java.util.List;

import Team2.DTO.DResourceDTO;
import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/resource/list")
public final class ResourceListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST_VIEW = "/WEB-INF/views/Resource/list.jsp";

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
            List<DResourceDTO> resources = container.getResourceService().listResources(userId, unitId);
            boolean isAdmin = container.getResourceService().isActiveAdmin(userId, unitId);

            request.setAttribute("unitId", unitId);
            request.setAttribute("resources", resources);
            request.setAttribute("isAdmin", Boolean.valueOf(isAdmin));
            request.setAttribute("errorMessage", resolveErrorMessage(request.getParameter("error")));
            request.getRequestDispatcher(LIST_VIEW).forward(request, response);
        } catch (SecurityException exception) {
            response.sendRedirect(request.getContextPath() + "/error/permission");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
        } catch (Exception exception) {
            getServletContext().log("Resource 목록 조회 중 오류가 발생했습니다.", exception);
            throw new ServletException("Resource 목록을 조회할 수 없습니다.", exception);
        }
    }

    private String resolveErrorMessage(String errorCode) {
        if ("active-loan".equals(errorCode)) {
            return "진행 중인 대여가 있어 Resource를 삭제할 수 없습니다.";
        }
        if ("valid-reservation".equals(errorCode)) {
            return "유효한 예약이 있어 Resource를 삭제할 수 없습니다.";
        }
        if ("already-unavailable".equals(errorCode)) {
            return "이미 삭제된 Resource입니다.";
        }
        if ("delete-failed".equals(errorCode)) {
            return "Resource 삭제를 처리할 수 없습니다.";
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
