package Team2.Controller.Error;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 
 * 페널티 화면을 사용자에게 제공하기 위한 내부 컨트롤러입니다.
 * Parent 경로 : /penalty
 */
@WebServlet("/Error/Permission")
public class PermissionErrorServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub

		req.getRequestDispatcher("/WEB-INF/views/Error/Permission.jsp").forward(req, resp);
	}

}
