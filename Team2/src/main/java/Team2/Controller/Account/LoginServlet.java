package Team2.Controller.Account;

import java.io.IOException;
import java.util.Optional;

import Team2.DTO.DUserDTO;
import Team2.Service.UserService;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/account/login")
public final class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LOGIN_VIEW = "/WEB-INF/views/account/login.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") instanceof Long) {
            response.sendRedirect(request.getContextPath() + "/unit/list");
            return;
        }

        Object registeredUserId = session == null ? null : session.getAttribute("registeredUserId");
        if (registeredUserId instanceof Long) {
            request.setAttribute(
                    "successMessage",
                    "회원가입이 완료되었습니다. 사용자 ID는 " + registeredUserId + "입니다.");
            session.removeAttribute("registeredUserId");
        }

        request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        Long userId = parseUserId(request.getParameter("userId"));
        if (userId == null) {
            forwardWithError(request, response, "사용자 ID는 1 이상의 숫자로 입력해 주세요.");
            return;
        }

        UserService userService = getWebAppContainer().getUserService();
        try {
            Optional<DUserDTO> user = userService.findLoginUser(userId);

            if (user.isEmpty()) {
                forwardWithError(request, response, "존재하지 않는 사용자 ID입니다.");
                return;
            }

            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("userId", Long.valueOf(user.get().getUserId()));
            response.sendRedirect(request.getContextPath() + "/unit/list");
        } catch (IllegalStateException exception) {
            forwardWithError(request, response, exception.getMessage());
        } catch (Exception exception) {
            getServletContext().log("로그인 처리 중 오류가 발생했습니다.", exception);
            forwardWithError(request, response, "로그인 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    private WebAppContainer getWebAppContainer() throws ServletException {
        Object attribute = getServletContext().getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
        if (attribute instanceof WebAppContainer container) {
            return container;
        }
        throw new ServletException("웹 애플리케이션 초기화가 완료되지 않았습니다.");
    }

    private Long parseUserId(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            long userId = Long.parseLong(value.trim());
            return userId > 0 ? Long.valueOf(userId) : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
    }
}
