package Team2.Controller.Loan;

import java.io.IOException;
import java.util.HashMap;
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
 * 
 * 내가 예약한 모든 목록을 표시하고
 * 그 예약에 대해 예약 취소/대여하기 메뉴를 표시하고
 * 실제 대여가 이루어진 경우
 * 대여 정보 (loan/state)를 조회할 수 있도록 버튼을 표시합니다.
 * 
 * Parent 경로 : /loan/mystatus
 * 작성자 MyBaeJin
 * 2026 11 18
 * 
 */
@WebServlet("/loan/mystatus")
public class MyReservationStatusServlet extends HttpServlet {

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

			long userId = SessionManager.getUserId(req);
			List<DReservationDTO> reservations = container.getReservationService().listReservationsByUserId(userId, unitId);
			List<DLoanDTO> loans = container.getLoanService().listLoanByUserId(userId, unitId);
			HashMap<Long,  DLoanDTO> reservationToLoan = new HashMap<Long, DLoanDTO>();
			for(DLoanDTO loan : loans) {
				reservationToLoan.put(loan.getReservationId(), loan);
			}
			
			
			
			req.setAttribute("unitId", unitId);
			req.setAttribute("reservations", reservations);
			req.setAttribute("loans", loans);
			req.setAttribute("reservationToLoan", reservationToLoan);
			
			
			
        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
		
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		
		req.getRequestDispatcher("/WEB-INF/views/reservation/mystatus.jsp").forward(req, resp);
	}
	



    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
    }
    
}
