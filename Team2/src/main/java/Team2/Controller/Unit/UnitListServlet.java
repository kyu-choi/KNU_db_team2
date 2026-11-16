package Team2.Controller.Unit;

import java.io.IOException;
import java.util.List;

import Team2.DTO.DUnitDTO;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/unit/list")
public final class UnitListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST_VIEW = "/WEB-INF/views/Unit/list.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<DUnitDTO> units = getWebAppContainer().getUnitService().listUnits();
            request.setAttribute("units", units);
            request.getRequestDispatcher(LIST_VIEW).forward(request, response);
        } catch (Exception exception) {
            getServletContext().log("Unit 목록 조회 중 오류가 발생했습니다.", exception);
            throw new ServletException("Unit 목록을 조회할 수 없습니다.", exception);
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
