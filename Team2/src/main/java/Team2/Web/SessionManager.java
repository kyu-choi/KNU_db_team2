package Team2.Global;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SessionManager {
	
	public static void login(HttpServletRequest req, long userId) {
		HttpSession hs = req.getSession();
		hs.setAttribute("userId",userId);
	}
	
	public static void logout(HttpServletRequest req) {
		HttpSession hs = req.getSession();
		if(hs!=null)
		hs.invalidate();
	}
	
	public static Long getUserId(HttpServletRequest req) {
		HttpSession hs = req.getSession(false);
		if(hs==null)
			return null;
		
		Object savedData =  hs.getAttribute("userId");;
		if(savedData==null)
			return null;
		
		return (Long)savedData;
	}
	
	public static Boolean isLogin(HttpServletRequest req) {
		if(getUserId(req)!=null)
			return true;
		return false;
	}
}
