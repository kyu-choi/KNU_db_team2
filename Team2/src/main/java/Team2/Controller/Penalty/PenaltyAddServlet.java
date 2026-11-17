package Team2.Controller.Penalty;

import java.io.IOException;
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
 * 페널티 화면을 사용자에게 제공하기 위한 내부 컨트롤러입니다.
 * Parent 경로 :/penalty/admin/add
 * 작성자 MyBaeJin
 * 2026 11 16일 작성
 * 
 * 페널티 추가 화면 컨트롤러입니다.
 * GET 요청으로 대상 유닛 아이디와 부여할 대상 아이디를 받습니다.
 * 
 * 본 데이터베이스 수업 목적에 맞춰, 편의상 GET으로 받으며
 * 별도 인젝션 공격이나 보안상 XSS 방지 구문을 탑재하지는 않았습니다.
 * 
 * 실제 제출시에 폼 POST로 제출하며,
 * 유저 메인 화면에서 페널티 화면에서는 /penalty/admin/add?unitId=x&membershipId=x 로 호출합니다.
 * 
 * POST로 요청을 하는 경우 PERFORM을 수행합니다.
 */
@WebServlet("/penalty/admin/add")
public class PenaltyAddServlet extends HttpServlet {
	String VIEW="";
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
		
		
		req.getRequestDispatcher("/WEB-INF/views/penalty/add.jsp").forward(req, resp);
	}
	

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		try {
			
			String unitIdRaw = req.getParameter("unitId");
			String dstMembershipIdRaw = req.getParameter("membershipId");
			String loanIdRaw = req.getParameter("loanId");
			String scoreRaw = req.getParameter("score");
			String reasonRaw = req.getParameter("reason");
			
			long unitId = Long.parseLong(unitIdRaw);
			long dstMembershipId = Long.parseLong(dstMembershipIdRaw);
			Long loanId = Long.parseLong(loanIdRaw);
			if(loanId==-1)
				loanId=null;
			long score = Long.parseLong(scoreRaw);
			String reason = reasonRaw ;
			long userId = SessionManager.getUserId(req);
			
			
			//TODO 입력 검사
			

			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
		
			long idx = container.getPenaltyService().addPenaltyPoint(score, reason, dstMembershipId, userId, loanId);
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
		
		
		req.getRequestDispatcher("/WEB-INF/views/penalty/add_perform.jsp").forward(req, resp);
	
	}


    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/error/invalid.jsp").forward(request, response);
    }
    
}
