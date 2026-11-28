package Team2.Controller.Loan;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DResourceDTO;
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
 * <유닛 내 누구나 접근 가능>
 * 
 * 예약 가능한 자원 목록...
 * 현재 유닛 아이디를 넘기면 현재 유닛에서 예약이 가능한 모든 자원을 표시하고
 * 오른쪽에 예약하기 버튼을 나타냅니다.
 * 
 * 또한 해당 자원의 대여 상태를 볼 수 있는 대여 현황 보기 버튼을 표시합니다.
 * 
 * 
 * Parent 경로 : /loan/list
 * 작성자 MyBaeJin
 * 2026 11 18
 * 
 */
@WebServlet("/loan/list")
public class PublicReservationListServlet extends HttpServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub

		try {
			
			String unitIdRaw = req.getParameter("unitId");
			long unitId = Long.parseLong(unitIdRaw);
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			List<DResourceDTO> resources = container.getResourceService().listResources(unitId);
			
			req.setAttribute("unitId", unitId);
			req.setAttribute("resources", resources);
			
			
        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
		
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		
		req.getRequestDispatcher("/WEB-INF/views/reservation/list.jsp").forward(req, resp);
	}
	



    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
    }
    
}
