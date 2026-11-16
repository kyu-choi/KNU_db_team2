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
 * 이 클래스는 필터 클래스로
 * 로그인이 된 사용자인지 검증하고 로그인되지 않은 경우 오류 페이지로 리 다이렉트 합니다.
 * 
 * 이 프로젝트에서 로그인 페이지를 제외하고 모두 등록해야할 것으로 보입니다.
 * 
 * 권장 방식으로는 /UnitId/Loan/...이런 형태겠지만,
 * 이미 구 버전 방식의 get 파라메터로 유닛 정보를 받기로 협의되었기 때문에
 * 아래와 같은 형식으로 인자를 지정하였습니다.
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
