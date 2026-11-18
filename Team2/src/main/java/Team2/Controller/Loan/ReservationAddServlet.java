package Team2.Controller.Loan;

import java.io.IOException;
import java.time.LocalDateTime;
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
 * 
 * 예약하기 페이지
 * 
 * 특정 자원 아이디를 입력받고 요청하면
 * 해당 자원에 대해서 예약을 할 수 있는 페이지를 표시합니다.
 * 
 * 그리고 요청을 처리하여 예약을 수행합니다.
 * Parent 경로 : /loan/reserve
 * 작성자 MyBaeJin
 * 2026 11 18
 * 
 */
@WebServlet("/loan/reserve")
public class ReservationAddServlet extends HttpServlet {
	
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
			String resourceIdRaw = req.getParameter("resourceId");
			long resourceId = Long.parseLong(resourceIdRaw);
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			req.setAttribute("unitId", unitId);
			req.setAttribute("resourceId",resourceId);
			
			

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
		
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		
		req.getRequestDispatcher("/WEB-INF/views/reservation/add.jsp").forward(req, resp);
	}
	

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		try {
			
			String unitIdRaw = req.getParameter("unitId");
			String resourceIdRaw = req.getParameter("resourceId");
			String startDateRaw = req.getParameter("startDate");
			String endDateRaw = req.getParameter("endDate");
			
			long unitId = Long.parseLong(unitIdRaw);
			LocalDateTime startDate = LocalDateTime.parse(startDateRaw);
			LocalDateTime endDate = LocalDateTime.parse(endDateRaw);
			long resourceId = Long.parseLong(resourceIdRaw);
			long userId = SessionManager.getUserId(req);
			
			//TODO 입력 검사
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			
		
			Optional<DMembershipDTO> membershipDTO = container.getMembershipService().getMembershipByUserIdAndUnitId(userId, unitId);
			if(membershipDTO.isEmpty()) {

	            forwardWithError(req, resp,"잘못된 사용자 정보입니다.");
				return;
			}
			
			long idx = container.getReservationService().createReservation(userId, membershipDTO.get().getMembershipId(), resourceId, startDate, endDate);
			
			req.setAttribute("idx", idx);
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
		
		
		req.getRequestDispatcher("/WEB-INF/views/reservation/add_perform.jsp").forward(req, resp);
	
	}


    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/error/invalid.jsp").forward(request, response);
    }
    
}
