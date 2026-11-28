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
 * 실제 단일 예약건에 대한 대여 페이지입니다.
 * 
 * 
 * 사용자가 unitId와 특정 reservationId 을 들고오면
 * 대여할 것인지 물어보고
 * 현재 예약 건의 시작 시간보다 넘어간 경우 대여를 수행하는 페이지 입니다.
 * 
 * Parent 경로 : /loan/reserve
 * 작성자 MyBaeJin
 * 2026 11 18
 * 
 */
@WebServlet("/loan/loan")
public class LoanServlet extends HttpServlet {
	
	/**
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
			long userId = SessionManager.getUserId(req);
			long reservationId = Long.parseLong(reservationIdRaw);
			
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			req.setAttribute("unitId", unitId);
			req.setAttribute("reservationId",reservationId);
			
			

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
		
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		
		req.getRequestDispatcher("/WEB-INF/views/loan/loan.jsp").forward(req, resp);
	}
	

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		try {
			
			String unitIdRaw = req.getParameter("unitId");
			String reservationIdRaw = req.getParameter("reservationId");
			String returnDateRaw = req.getParameter("returnDate");
			
			long unitId = Long.parseLong(unitIdRaw);
			LocalDateTime returnDate = LocalDateTime.parse(returnDateRaw);
			long reservationId = Long.parseLong(reservationIdRaw);
			long userId = SessionManager.getUserId(req);
			
			//TODO 입력 검사
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			
			
		
			long idx = container.getLoanService().createLoan(userId, reservationId, returnDate);
			
			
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
		
		
		req.getRequestDispatcher("/WEB-INF/views/loan/loan_perform.jsp").forward(req, resp);
	
	}


    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
    }
    
}
