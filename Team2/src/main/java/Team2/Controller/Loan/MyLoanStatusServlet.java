package Team2.Controller.Loan;

import java.io.IOException;
import java.time.LocalDateTime;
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
 * "예약자의 입장에서"
 * 
 * 단일 대여(예약 아님)건에 대해 상태를 표시하고
 * 반납 할 것인지 정보를 표시합니다. (반납을 확인하는 페이지는 아님)
 * 
 * 단일 대여에 대한 대여 정보를 자세히 표시하는 폼입니다.
 * 
 * Parent 경로 : /loan/state
 * 작성자 MyBaeJin
 * 2026 11 18
 * 
 */
@WebServlet("/loan/state")
public class MyLoanStatusServlet extends HttpServlet {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub

		try {
			

			String unitIdRaw = req.getParameter("unitId");
			String loanIdRaw = req.getParameter("loanId");
			long unitId = Long.parseLong(unitIdRaw);
			long userId = SessionManager.getUserId(req);
			long loanId = Long.parseLong(loanIdRaw);
			
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			req.setAttribute("unitId", unitId);
			req.setAttribute("loanId",loanId);
			
			Optional<DLoanDTO> loanDTO = container.getLoanService().getLoanByLoanId(loanId);

			if(loanDTO.isEmpty()) {
	            forwardWithError(req, resp, "해당 예약이 존재하지 않습니다.");
	            return;
			}
			DLoanDTO loan = loanDTO.get();
			req.setAttribute("loan",loan);
	


			Optional<DReservationDTO> reservation = container.getReservationService().getReservationByReservationId(loan.getReservationId());
			
			if(reservation.isEmpty()) {
	            forwardWithError(req, resp, "해당 예약이 존재하지 않습니다.");
	            return;
			}
			req.setAttribute("reservation", reservation.get());

			List<DPhotoDTO> photos = container.getReturnPhotoService().listPhotos(loan.getLoanId());

			req.setAttribute("photos",photos);
			

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
            return;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		req.getRequestDispatcher("/WEB-INF/views/loan/state.jsp").forward(req, resp);
	}
	


    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
    }
    
}
