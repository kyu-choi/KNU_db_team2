package Team2.Controller.Loan;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DLoanDTO;
import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DReservationDTO;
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
 * 특정 자원의 전체 예약현황 보기 
 * 
 * 해당 자원을 누가 언제 예약 등록했는지 목록을 조회합니다.
 * 
 * Parent 경로 : /loan/resource_state
 * 작성자 MyBaeJin
 * 2026 11 18
 * 
 */
@WebServlet("/loan/resource_state")
public class PublicReservationStateAllView extends HttpServlet {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub

		try {
			

			String unitIdRaw = req.getParameter("unitId");
			String resourceIdRaw = req.getParameter("resourceId");
			long unitId = Long.parseLong(unitIdRaw);
			long resourceId = Long.parseLong(resourceIdRaw);
			long userId = SessionManager.getUserId(req);

			
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			req.setAttribute("unitId", unitId);

			List<DReservationDTO> allReservations = container.getReservationService().listReservationsByResourceId(resourceId);
			List<Long> loans = new LinkedList<Long>();
			for(DReservationDTO reservation : allReservations) {
				try {
					Optional<DLoanDTO> loanDTO = container.getLoanService().getLoanByReservation(reservation.getReservationId());
					if(loanDTO.isEmpty()==false) {
						loans.add(reservation.getReservationId());
					}
				}catch(IllegalStateException e) {
					
				}
			}
			
			req.setAttribute("unitId", unitId);
			req.setAttribute("reservations", allReservations);
			req.setAttribute("loanLongs", loans);
			

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
		
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		req.getRequestDispatcher("/WEB-INF/views/reservation/resource_reservation_state.jsp").forward(req, resp);
	}
	


    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
    }
    
}
