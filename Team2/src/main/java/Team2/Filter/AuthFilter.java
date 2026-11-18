package Team2.Filter;

import java.io.IOException;

import Team2.Web.SessionManager;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 로그인 여부를 검증하는 인증 필터이다.
 *
 * 인증이 필요한 URL에 대해 세션의 로그인 상태를 확인하며,
 * 미로그인 사용자는 인증 오류 페이지로 이동시킨다.
 *
 * Unit ID는 팀에서 합의한 방식에 따라
 * URL 경로가 아닌 요청 파라미터(unitId)로 전달한다.
 *
 * Unit 참여 여부와 관리자 권한은 별도로 검증한다.
 */
@WebFilter({
    "/Penalty/*",
    "/Loan/*",
    "/Notice/*",
    "/Unit/*",
    "/Resource/*",
    "/penalty/*",
    "/loan/*",
    "/notice/*",
    "/unit/*",
    "/resource/*"
})
public class AuthFilter implements Filter{

	@Override
	public void doFilter(ServletRequest arg0, ServletResponse arg1, FilterChain arg2)
			throws IOException, ServletException {
		// TODO Auto-generated method stub
		
		HttpServletResponse response = (HttpServletResponse)arg1;
		HttpServletRequest request = (HttpServletRequest) arg0;
		
		boolean isLogined = SessionManager.isLogin(request);
		if(isLogined==false) {
			response.sendRedirect(request.getContextPath()+"/error/auth");
			return;
		}
		
		
		
		arg2.doFilter(arg0, arg1);
		
		
	}

}
