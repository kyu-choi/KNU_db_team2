package Team2.Controller.Loan;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DLoanDTO;
import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DPhotoDTO;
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
 * 특정 예약의 대여 상황 보기
 * 
 * 특정 '예약' 번호에 대해 '대여 정보' 및 반납 정보를 조회합니다.
 * 
 * Parent 경로 : /loan/loan_state
 * 작성자 MyBaeJin
 * 2026 11 18
 * 
 */
@WebServlet("/loan/loan_state")
public class PublicLoanStateView extends HttpServlet {
	
	/**
	 * 
	 * 
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub

		try {
			

			String unitIdRaw = req.getParameter("unitId");
			String reservationIdRaw = req.getParameter("reservationId");
			long unitId = Long.parseLong(unitIdRaw);
			long reservationId = Long.parseLong(reservationIdRaw);
			long userId = SessionManager.getUserId(req);

			
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			req.setAttribute("unitId", unitId);
			req.setAttribute("reservationId", reservationId);

			Optional<DReservationDTO> reservation = container.getReservationService().getReservationByReservationId(reservationId);
			if(reservation.isEmpty()) {
	            forwardWithError(req, resp, "해당 예약이 존재하지 않습니다.");
	            return;
			}
			req.setAttribute("reservation", reservation.get());
			
			Optional<DLoanDTO> loanDTO = container.getLoanService().getLoanByReservation(reservationId);
			if(loanDTO.isPresent()) {
				DLoanDTO loan = loanDTO.get();
				req.setAttribute("loan",loan);
				//대여 정보가 있는 경우
				
				List<DPhotoDTO> photos = container.getReturnPhotoService().listPhotos(loan.getLoanId());

				req.setAttribute("photos",photos);

			}

			

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		req.getRequestDispatcher("/WEB-INF/views/loan/loan_state.jsp").forward(req, resp);
	}
	


    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
    }
    
}
