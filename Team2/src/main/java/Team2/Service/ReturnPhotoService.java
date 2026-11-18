package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DPhotoDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.MembershipRepository;
import Team2.Repository.PenaltyRepository;
import Team2.Repository.ReturnPhotoRepository;

public class ReturnPhotoService extends ServiceBase {

	private final ReturnPhotoRepository returnPhotoRepository;

	public ReturnPhotoService(DatabasePool dbPool, ReturnPhotoRepository returnPhotoRepository) {
		super(dbPool);

		this.returnPhotoRepository = returnPhotoRepository;
	}

	/***
	 * 대상 사용자에게 벌점을 부여합니다.
	 * 
	 * @param pointDelta
	 * @param reason
	 * @param penalizedMembershipId 벌점 부여 대상
	 * @param processorMembershipId 이 작업을 수행하는 Actor의 멤버
	 * @param loanId                관련된 대여 정보 (null 가능)
	 * @return
	 * @throws Exception
	 */
	private long addReturnPhoto(Connection conn, long loanId, String filePath) throws Exception {

		try {
			
			long photoNumber = System.currentTimeMillis();
			
			long resultIndex = returnPhotoRepository.addPhoto(conn, loanId, photoNumber, filePath);
			
			
			return resultIndex;

		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public long addReturnPhoto( long loanId, String filePath) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			long result = addReturnPhoto(conn, loanId, filePath);
			this.commit(conn);
			return result;

		} catch (Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	}

	
	private List<DPhotoDTO> listPhotos(Connection conn, long loanId) throws Exception {

		try {

			List<DPhotoDTO> photos = returnPhotoRepository.listPhotos(conn, loanId);
			
			return photos;

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw new Exception("Internal Server Error : " + e.getMessage());

		}
	}

	public List<DPhotoDTO> listPhotos( long loanId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			return listPhotos(conn , loanId);

		} catch (Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	}

}
