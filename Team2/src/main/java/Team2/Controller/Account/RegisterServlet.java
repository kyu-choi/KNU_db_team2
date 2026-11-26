package Team2.Controller.Account;

import java.io.IOException;

import Team2.Service.UserService;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/account/register")
public final class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String REGISTER_VIEW = "/WEB-INF/views/account/register.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") instanceof Long) {
            response.sendRedirect(request.getContextPath() + "/unit/list");
            return;
        }

        request.getRequestDispatcher(REGISTER_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        UserService userService = getWebAppContainer().getUserService();
        try {
            String validatedName = userService.validateUserName(request.getParameter("name"));
            long userId = userService.registerUser(validatedName);

            request.getSession(true).setAttribute("registeredUserId", Long.valueOf(userId));
            response.sendRedirect(request.getContextPath() + "/account/login");
        } catch (IllegalArgumentException exception) {
            forwardWithError(request, response, exception.getMessage());
        } catch (Exception exception) {
            getServletContext().log("회원가입 처리 중 오류가 발생했습니다.", exception);
            forwardWithError(
                    request,
                    response,
                    "회원가입 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
        }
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
        request.getRequestDispatcher(REGISTER_VIEW).forward(request, response);
    }
}
