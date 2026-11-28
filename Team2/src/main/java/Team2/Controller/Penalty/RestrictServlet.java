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
 * 제한 화면을 사용자에게 출력하고 제한을 수행하는 컨트롤러입니다.
 * Parent 경로 : /penalty/admin/unban
 * 작성자 MyBaeJin
 * 2026 11 17일 작성
 * 
 */
@WebServlet("/penalty/admin/restrict")
public class RestrictServlet extends HttpServlet {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub

		try {
			
			String unitIdRaw = req.getParameter("unitId");
			String dstMembershipIdRaw = req.getParameter("membershipId");
			long unitId = Long.parseLong(unitIdRaw);
			long dstMembershipId = Long.parseLong(dstMembershipIdRaw);
			
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
			boolean findError=false;
			
			String dstName="";
			long dstId = -1;
			List<DMembershipDTO> members =container.getMembershipService().listMembershipsByUnitId(unitId);
			for(DMembershipDTO dto : members) {
				if(dto.getMembershipId()==dstMembershipId)
					dstId = dto.getUserId();
			}
			if(dstId==-1) {
				findError=true;
			}else {
				Optional<DUserDTO> user= container.getUserService().findLoginUser(dstId);
				
				dstName = user.get().getName();
				if(user.isEmpty()) {
					findError=true;
				}
			}
			
			if(findError) {
	            forwardWithError(req, resp,"사용자 정보가 존재하지 않습니다.");
				return;
			}
			
			req.setAttribute("dstName", dstName);
			req.setAttribute("unitId", unitId);
			req.setAttribute("membershipId", dstMembershipId);
			

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
		
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		
		req.getRequestDispatcher("/WEB-INF/views/restrict/add.jsp").forward(req, resp);
	}
	

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		try {
			
			String unitIdRaw = req.getParameter("unitId");
			String dstMembershipIdRaw = req.getParameter("membershipId");
			String dateRaw = req.getParameter("date");
			String reasonRaw = req.getParameter("reason");
			
			long unitId = Long.parseLong(unitIdRaw);
			long dstMembershipId = Long.parseLong(dstMembershipIdRaw);
			LocalDateTime dateTime = LocalDateTime.parse(dateRaw);
			String reason = reasonRaw ;
			long userId = SessionManager.getUserId(req);
			
			
			//TODO 입력 검사
			

			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
		
			long idx = container.getRestrictionService().addRestriction(dateTime, reason, dstMembershipId, userId);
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
		
		
		req.getRequestDispatcher("/WEB-INF/views/restrict/add_perform.jsp").forward(req, resp);
	
	}


    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
    }
    
}
