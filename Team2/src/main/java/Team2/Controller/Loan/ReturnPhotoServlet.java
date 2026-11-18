package Team2.Controller.Loan;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DPhotoDTO;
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
 * 사진 파일을 조회하고 반환을 수행합니다.
 * 
 * * 경고
 * 본 작업은 모든 시나리오에서 테스트되지 않았습니다.
 * 보안상 고려하지 않은 영역이 존재합니다.
 * 
 * Parent 경로 : /loan/photo
 * 작성자 MyBaeJin 2026 11 19
 * 
 */
@WebServlet("/loan/photo")
@MultipartConfig
public class ReturnPhotoServlet extends HttpServlet {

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
			String photoNoRaw = req.getParameter("photoNo");
			long unitId = Long.parseLong(unitIdRaw);
			long userId = SessionManager.getUserId(req);
			long loanId = Long.parseLong(loanIdRaw);
			long photoNo = Long.parseLong(photoNoRaw);

			ServletContext context = req.getServletContext();
			WebAppContainer container = (WebAppContainer) context.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);

			//반환 파일은 무조건 JPEG라고 가정...
			resp.setContentType("image/jpeg");

			/**
			 * 해당 유닛 내 포토인지 확인해야하지만 생략합니다.
			 * PHOTONO 를 아는 사용자만 접근한다는 가정하
			 */
			/**
			 * 보안상으로도 로직적으로도 좋은 방법이 아니나,
			 * 과제와 작업 시간 제한으로 인한
			 * 보안 및 추후 재사용 코드, 가독성을 크게 신경쓰지 않았습니다.
			 */
			List<DPhotoDTO> photoDTO = container.getReturnPhotoService().listPhotos(loanId);
			
			if(photoDTO.isEmpty()) {
				forwardWithError(req, resp, "포토가 존재하지 않습니다!");
				return;
			}
			String path = null;
			for(DPhotoDTO photos : photoDTO) {
				if(photos.getPhotoNo()==photoNo) {
					path = photos.getPhotoPath();
				}
			}


			String root = getServletContext().getRealPath("uploads");
			
			//원래 이렇게 할 의도는 없었는데.. 서블릿 컨텍스트 상대 경로 문제로
			//인자로 넘기게됨
			FileTools.checkDirectory(root);
			
			File f = new File(FileTools.getFilePath(root) + "/" + path);
			try (InputStream in = new FileInputStream(f);
				OutputStream out = resp.getOutputStream()) {
				
				in.transferTo(out);
			}
			
			 

		} catch (IllegalStateException exception) {
			forwardWithError(req, resp, exception.getMessage());
			return;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();

			forwardWithError(req, resp, e.getMessage());
			return;
		}


	}

	private void forwardWithError(HttpServletRequest request, HttpServletResponse response, String errorMessage)
			throws ServletException, IOException {
		request.setAttribute("errorMessage", errorMessage);
		request.getRequestDispatcher("/WEB-INF/views/error/invalid.jsp").forward(request, response);
	}

}
