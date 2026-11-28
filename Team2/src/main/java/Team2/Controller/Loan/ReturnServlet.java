package Team2.Controller.Loan;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DResourceDTO;
import Team2.DTO.DUserDTO;
import Team2.Global.FileTools;
import Team2.Web.SessionManager;
import Team2.Web.WebAppContainer;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

/**
 * 
 * 반납을 수행할 수 있도록 페이지를 표시하고
 * 실제 반납 처리를 수행합니다.,
 * 
 * 이 때 파일 업로드를 처리합니다.
 * Parent 경로 : /loan/return
 * 작성자 MyBaeJin 2026 11 18
 * 
 */
@WebServlet("/loan/return")
@MultipartConfig
public class ReturnServlet extends HttpServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub

		try {

			String unitIdRaw = req.getParameter("unitId");
			String loanIdRaw = req.getParameter("loanId");
			long unitId = Long.parseLong(unitIdRaw);
			long userId = SessionManager.getUserId(req);
			long loanId = Long.parseLong(loanIdRaw);

			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer) context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);

			req.setAttribute("unitId", unitId);
			req.setAttribute("loanId", loanId);

		} catch (IllegalStateException exception) {
			forwardWithError(req, resp, exception.getMessage());
			return;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

			forwardWithError(req, resp, e.getMessage());
			return;
		}

		// req.setAttribute(LEGACY_DO_HEAD, resp);

		req.getRequestDispatcher("/WEB-INF/views/loan/return.jsp").forward(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		try {
		
		String unitIdRaw = req.getParameter("unitId");

		String loanIdRaw = req.getParameter("loanId");
		String description = req.getParameter("description");
		long unitId = Long.parseLong(unitIdRaw);
		long userId = SessionManager.getUserId(req);
		long loanId = Long.parseLong(loanIdRaw);
		

		
		Part part = req.getPart("file");
		String fileName = part.getSubmittedFileName();
		System.out.println(fileName);
		String contentType = part.getContentType();

		if (!(fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg")
				|| fileName.toLowerCase().endsWith(".png"))
				|| !(contentType.equalsIgnoreCase("image/jpeg") || contentType.equalsIgnoreCase("image/png"))) {
			forwardWithError(req, resp, "업로드 하려는 파일이 잘못되었습니다.");
			return;
		}

		String extension = fileName.split("\\.")[1];
		
		
		ServletContext context = req.getServletContext();
		WebAppContainer container = (WebAppContainer) context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
		
		int result = container.getLoanService().returnLoan(userId, loanId, description);
		if(result==0) {

            forwardWithError(req, resp, "처리 결과가 없습니다.");
            return;
		}


		String latestFileName = FileTools.getRandomFileName(extension);
		long photoId = container.getReturnPhotoService().addReturnPhoto(loanId,latestFileName); 
		
		req.setAttribute("idx", photoId);
		req.setAttribute("loanId", loanId);
		req.setAttribute("unitId", unitId);

		
		/**
		 * 
		 * 
		 * 
		 * Photo Upload
		 * 
		 * 
		 * 
		 */


		String root = getServletContext().getRealPath("uploads");
		
		//원래 이렇게 할 의도는 없었는데.. 서블릿 컨텍스트 상대 경로 문제로
		//인자로 넘기게됨
		FileTools.checkDirectory(root);
		part.write(FileTools.getFilePath(root) + "/" + latestFileName);

		
		
		
		req.getRequestDispatcher("/WEB-INF/views/loan/return_perform.jsp").forward(req, resp);
		  } catch (IllegalStateException exception) {
	            forwardWithError(req, resp, exception.getMessage());
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();

	            forwardWithError(req, resp,e.getMessage());
				return;
			}
		
			
	}

	private void forwardWithError(HttpServletRequest request, HttpServletResponse response, String errorMessage)
			throws ServletException, IOException {
		request.setAttribute("errorMessage", errorMessage);
		request.getRequestDispatcher("/WEB-INF/views/Error/Invalid.jsp").forward(request, response);
	}

}
