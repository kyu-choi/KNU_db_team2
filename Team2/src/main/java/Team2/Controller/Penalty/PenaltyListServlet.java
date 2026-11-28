package Team2.Controller.Penalty;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DRestrictionDTO;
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
 * Parent 경로 : /penalty/admin/list
 * 작성자 MyBaeJin
 * 2026 11 16일 작성
 * 
 * 관리자용 모든 멤버별 페널티 기록을 사용자에게 표시합니다.
 */
@WebServlet("/penalty/admin/list")
public class PenaltyListServlet extends HttpServlet {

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
			long userId = SessionManager.getUserId(req);
			
			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);

			
			List<DPenaltyDTO> penalties =container.getPenaltyService().listPenaltyByManagementUnitId(userId, unitId);
			req.setAttribute("penalties", penalties);
			req.setAttribute("unitId", unitId);
			

			List<DMembershipDTO> members =container.getMembershipService().listMembershipsByUnitId(unitId);
			List<DRestrictionDTO> restrictions = new ArrayList<DRestrictionDTO>();
			
			for(DMembershipDTO member : members) {
				
				Optional<DRestrictionDTO> dtos =  container.getRestrictionService().getRestrictionByMembershipId(member.getMembershipId());
				
				if(dtos.isEmpty()==false)
				restrictions.add(dtos.get());
			}
			req.setAttribute("restrictions", restrictions);
			

        } catch (IllegalStateException exception) {
            forwardWithError(req, resp, exception.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

            forwardWithError(req, resp,e.getMessage());
			return;
		}
	
	
		
		
		//req.setAttribute(LEGACY_DO_HEAD, resp);
		
		
		req.getRequestDispatcher("/WEB-INF/views/penalty/list.jsp").forward(req, resp);
	}
	
    private void forwardWithError(
            HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
    }

}
