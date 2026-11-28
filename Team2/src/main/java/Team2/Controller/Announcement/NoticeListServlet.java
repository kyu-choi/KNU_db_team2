package Team2.Controller.Announcement;

import java.io.IOException;
import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/notice/list")
public final class NoticeListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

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
            WebAppContainer container = getWebAppContainer();
            request.setAttribute("notices", container.getNoticeService().listNotice(userId, unitId));
            request.setAttribute("isAdmin", container.getNoticeService().isActiveAdmin(userId, unitId));
            request.setAttribute("unitId", unitId);
            if ("delete-failed".equals(request.getParameter("error"))) {
                request.setAttribute("errorMessage", "공지사항을 삭제할 수 없습니다.");
            }
            request.getRequestDispatcher("/WEB-INF/views/Announcement/list.jsp").forward(request, response);
        } catch (SecurityException exception) {
            response.sendRedirect(request.getContextPath() + "/error/permission");
        } catch (Exception exception) {
            getServletContext().log("공지사항 목록 조회 실패", exception);
            response.sendRedirect(request.getContextPath() + "/error/invalid");
        }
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
