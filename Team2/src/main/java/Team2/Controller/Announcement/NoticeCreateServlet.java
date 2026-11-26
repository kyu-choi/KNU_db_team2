package Team2.Controller.Announcement;

import java.io.IOException;
import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/notice/create")
public final class NoticeCreateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/Announcement/create.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = SessionManager.getUserId(request);
        Long unitId = parsePositiveId(request.getParameter("unitId"));
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/error/auth");
            return;
        }
        if (unitId == null) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
            return;
        }

        try {
            if (!getWebAppContainer().getNoticeService().isActiveAdmin(userId, unitId)) {
                response.sendRedirect(request.getContextPath() + "/error/permission");
                return;
            }
            request.setAttribute("unitId", unitId);
            request.getRequestDispatcher(VIEW).forward(request, response);
        } catch (Exception exception) {
            getServletContext().log("공지사항 등록 화면 조회 실패", exception);
            response.sendRedirect(request.getContextPath() + "/error/invalid");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Long userId = SessionManager.getUserId(request);
        Long unitId = parsePositiveId(request.getParameter("unitId"));
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/error/auth");
            return;
        }
        if (unitId == null) {
            response.sendRedirect(request.getContextPath() + "/error/invalid");
            return;
        }

        String title = request.getParameter("title");
        String content = request.getParameter("content");
        try {
            getWebAppContainer().getNoticeService().addNotice(title, content, userId, unitId);
            response.sendRedirect(request.getContextPath() + "/notice/list?unitId=" + unitId);
        } catch (SecurityException exception) {
            response.sendRedirect(request.getContextPath() + "/error/permission");
        } catch (IllegalArgumentException exception) {
            forwardWithError(request, response, unitId, title, content, "제목과 내용을 입력해 주세요.");
        } catch (Exception exception) {
            getServletContext().log("공지사항 등록 실패", exception);
            forwardWithError(request, response, unitId, title, content, "공지사항을 등록할 수 없습니다.");
        }
    }

    private void forwardWithError(HttpServletRequest request, HttpServletResponse response,
            long unitId, String title, String content, String message) throws ServletException, IOException {
        request.setAttribute("unitId", unitId);
        request.setAttribute("title", title);
        request.setAttribute("content", content);
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private Long parsePositiveId(String value) {
        try {
            long id = Long.parseLong(value == null ? "" : value.trim());
            return id > 0 ? Long.valueOf(id) : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private WebAppContainer getWebAppContainer() throws ServletException {
        Object attribute = getServletContext().getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
        if (attribute instanceof WebAppContainer container) return container;
        throw new ServletException("웹 애플리케이션 초기화가 완료되지 않았습니다.");
    }

}
