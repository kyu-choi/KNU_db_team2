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
 * 예약 취소 페이지
 * 특정 예약 아이디를 넘기면
 * 해당 예약을 취소할 수 있도록 폼과 요청을 수행합니다.
 * 
 * Parent 경로 : /loan/cancel
 * 작성자 MyBaeJin
 * 2026 11 18
 * 
 */
@WebServlet("/loan/cancel")
public class ReservationCancelServlet extends HttpServlet {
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
			String reservationIdRaw = req.getParameter("reservationId");
			long reservationId = Long.parseLong(reservationIdRaw);
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			req.setAttribute("unitId", unitId);
			req.setAttribute("reservationId", reservationId);
			
			

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
		
		
		req.getRequestDispatcher("/WEB-INF/views/reservation/cancel.jsp").forward(req, resp);
	}
	

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		try {
			
			String unitIdRaw = req.getParameter("unitId");
			String reservationIdRaw = req.getParameter("reservationId");
			long unitId = Long.parseLong(unitIdRaw);
			long userId = SessionManager.getUserId(req);
			long reservationId = Long.parseLong(reservationIdRaw);
			
			//TODO 입력 검사
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			
			long idx = container.getReservationService().cancelReservation(userId,reservationId );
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
		
		
		req.getRequestDispatcher("/WEB-INF/views/reservation/cancel_perform.jsp").forward(req, resp);
	
	}


    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/error/invalid.jsp").forward(request, response);
    }
    
}
