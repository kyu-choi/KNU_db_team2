package Team2.Controller.Penalty;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DUserDTO;
import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 
 * 제한 적용 화면을 사용자에게 출력하고 제한 적용을 수행하는 컨트롤러입니다.
 * Parent 경로 : /penalty/admin/restrict
 * 작성자 MyBaeJin
 * 2026 11 17일 작성
 * 
 */
@WebServlet("/penalty/status")
public class MyRestrictStatustServlet extends HttpServlet {	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub

		try {
			
			String unitIdRaw = req.getParameter("unitId");
			long unitId = Long.parseLong(unitIdRaw);
			long userId = SessionManager.getUserId(req);
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);

		
			List<DPenaltyDTO> penalties =container.getPenaltyService().listPenalty(userId, unitId);
			req.setAttribute("penalties", penalties);
			req.setAttribute("unitId", unitId);

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
	
		
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		
		req.getRequestDispatcher("/WEB-INF/views/penalty/mystatus.jsp").forward(req, resp);
	}
	
    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/error/invalid.jsp").forward(request, response);
    }

}
