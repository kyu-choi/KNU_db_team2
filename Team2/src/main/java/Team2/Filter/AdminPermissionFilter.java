package Team2.Filter;

import java.io.IOException;
import java.util.Optional;

import Team2.DTO.DUserDTO;
import Team2.Web.WebAppContainer;
import Team2.Web.SessionManager;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 이 클래스는 필터 클래스로
 * 로그인 된 사용자중 관리자 권한을 가지고 있는 사용자만 접근을 허가 합니다.
 * 
 * 주로 어드민 전용 페이지에 사용하며, 임의로 /Features/admin/* 형태로 등록해두었습니다.
 * 필요에 따라 수정하면 될 것 같아요.
 * 
 * 여기에 등록된 페이지(폼)들은 반드시 요청 인자에 unitId 가 포함돼서 들어와야 합니다.
 */
@WebFilter({"/Penalty/admin/*",
	"/Loan/admin/*",
	"/Notice/admin/*",
	"/Unit/admin/*",
	"/Resource/admin/*"})
public class AdminPermissionFilter implements Filter{

	@Override
	public void doFilter(ServletRequest arg0, ServletResponse arg1, FilterChain arg2)
			throws IOException, ServletException {
		// TODO Auto-generated method stub
		
		HttpServletResponse response = (HttpServletResponse)arg1;
		HttpServletRequest request = (HttpServletRequest) arg0;
		
		//로그인된 사용자인지 확인합니다.
		boolean isLogined = SessionManager.isLogin(request);
		if(isLogined==false) {
			response.sendRedirect(request.getContextPath()+"/Error/Auth");
			return;
		}
		
		
		//파라메터로부터 유닛 아이디를 가져오고 비어있지 않는 지 검사합니다.
		String unitIdRaw = request.getParameter("unitId");
		Long unitId=null;
		boolean isUnitId=false;
		if(unitIdRaw==null || unitIdRaw.trim().equalsIgnoreCase(""))
		{
			isUnitId=false;
		}else {
			
			
			//유닛 아이디를 변환하고 오류가 발생하지 않는지 확인합니다.
			try {
				unitId = Long.parseLong(unitIdRaw);
				isUnitId=true;
			}catch(Exception ea) {
			
			}
			
		}
		if(isUnitId==false) {
			response.sendRedirect(request.getContextPath()+"/Error/Invalid");
			return;
		}
		
		
		//유닛이 정상적으로 존재하고 해당 유저아이디가 해당 유닛의 관리자인지 확인합니다.
		boolean isPermission=false;
		Long userId = SessionManager.getUserId(request);
		try {
			ServletContext context = request.getServletContext();
			WebAppContainer container = (WebAppContainer)context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);


			Optional<DUserDTO> userDTO=container.getUserService().findLoginUser(userId);
			if(userDTO!=null) {

				
				if(container.getMembershipService().isAdminByUserId(userId,unitId))
					isPermission=true;
				
				
				
			}
			
		
		} catch (Exception e) {
			isPermission=false;
			return;
		}
		
		if(isPermission)
			arg2.doFilter(arg0, arg1);
		else
			response.sendRedirect(request.getContextPath()+ "/Error/Permission");
		
	}

}
