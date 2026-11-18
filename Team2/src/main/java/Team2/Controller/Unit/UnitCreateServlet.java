package Team2.Controller.Unit;

import java.io.IOException;

import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/unit/create")
public final class UnitCreateServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String CREATE_VIEW = "/WEB-INF/views/Unit/create.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(CREATE_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        Long userId = SessionManager.getUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/error/auth");
            return;
        }

        Boolean privateUnit = parsePrivateUnit(request.getParameter("visibility"));
        if (privateUnit == null) {
            forwardWithError(request, response, "공개 또는 비공개 여부를 선택해 주세요.");
            return;
        }

        try {
            long unitId = getWebAppContainer().getUnitService().createUnitAndReturnId(
                    userId,
                    request.getParameter("name"),
                    request.getParameter("description"),
                    privateUnit.booleanValue(),
                    request.getParameter("inviteCode"));

            response.sendRedirect(request.getContextPath() + "/unit/detail?unitId=" + unitId);
        } catch (IllegalArgumentException exception) {
            forwardWithError(request, response, exception.getMessage());
        } catch (Exception exception) {
            getServletContext().log("Unit 생성 중 오류가 발생했습니다.", exception);
            forwardWithError(
                    request,
                    response,
                    "Unit 생성 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    private Boolean parsePrivateUnit(String visibility) {
        if ("PUBLIC".equals(visibility)) {
            return Boolean.FALSE;
        }
        if ("PRIVATE".equals(visibility)) {
            return Boolean.TRUE;
        }
        return null;
    }

    private WebAppContainer getWebAppContainer() throws ServletException {
        Object attribute = getServletContext().getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
        if (attribute instanceof WebAppContainer container) {
            return container;
        }
        throw new ServletException("웹 애플리케이션 초기화가 완료되지 않았습니다.");
    }

    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher(CREATE_VIEW).forward(request, response);
    }
}
