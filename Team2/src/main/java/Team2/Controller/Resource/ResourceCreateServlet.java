package Team2.Controller.Resource;

import java.io.IOException;

import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/resource/create")
public final class ResourceCreateServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String CREATE_VIEW = "/WEB-INF/views/Resource/create.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long unitId = parsePositiveId(request.getParameter("unitId"));
        Long userId = SessionManager.getUserId(request);
        if (unitId == null) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
            return;
        }
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/error/auth");
            return;
        }

        try {
            if (!getWebAppContainer().getResourceService().isActiveAdmin(userId, unitId)) {
                response.sendRedirect(request.getContextPath() + "/error/permission");
                return;
            }
            request.setAttribute("unitId", unitId);
            request.getRequestDispatcher(CREATE_VIEW).forward(request, response);
        } catch (IllegalArgumentException exception) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
        } catch (Exception exception) {
            getServletContext().log("Resource 등록 화면 권한 확인 중 오류가 발생했습니다.", exception);
            throw new ServletException("Resource 등록 화면을 표시할 수 없습니다.", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long unitId = parsePositiveId(request.getParameter("unitId"));
        Long userId = SessionManager.getUserId(request);
        if (unitId == null) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
            return;
        }
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/error/auth");
            return;
        }

        String name = request.getParameter("name");
        String location = request.getParameter("location");
        String description = request.getParameter("description");
        String resourceType = request.getParameter("resourceType");

        try {
            getWebAppContainer().getResourceService().addResource(
                    userId, unitId, location, name, description, resourceType);
            response.sendRedirect(request.getContextPath() + "/resource/list?unitId=" + unitId);
        } catch (SecurityException exception) {
            response.sendRedirect(request.getContextPath() + "/error/permission");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            forwardWithInput(request, response, unitId, name, location, description, resourceType,
                    exception.getMessage());
        } catch (Exception exception) {
            getServletContext().log("Resource 등록 중 오류가 발생했습니다.", exception);
            forwardWithInput(request, response, unitId, name, location, description, resourceType,
                    "Resource 등록을 처리할 수 없습니다.");
        }
    }

    private void forwardWithInput(HttpServletRequest request, HttpServletResponse response, Long unitId,
            String name, String location, String description, String resourceType, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("unitId", unitId);
        request.setAttribute("name", name);
        request.setAttribute("location", location);
        request.setAttribute("description", description);
        request.setAttribute("resourceType", resourceType);
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher(CREATE_VIEW).forward(request, response);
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
