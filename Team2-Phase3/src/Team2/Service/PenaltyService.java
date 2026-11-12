package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.MembershipRepository;
import Team2.Repository.PenaltyRepository;

public class PenaltyService extends ServiceBase {

	private final MembershipService membershipService;

	private final PenaltyRepository penaltyRepository;

	private final MembershipRepository membershipRepository;

	public PenaltyService(DatabasePool dbPool, PenaltyRepository penaltyRepository, MembershipService membershipService,
			MembershipRepository membershipRepository) {
		super(dbPool);
		this.membershipRepository = membershipRepository;
		this.penaltyRepository = penaltyRepository;
		this.membershipService = membershipService;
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
	private long addPenaltyPoint(Connection conn, long pointDelta, String reason, long penalizedMembershipId, long actorUserId,
			Long loanId) throws Exception {

		try {

			if (reason == null)
				reason = "사유 없음";

			// TODO penalizedMembershipId가 속하는 유닛 ID가져오기
			long unitId = membershipService.getUnitIdByMembershipId(conn,penalizedMembershipId);

			Optional<DMembershipDTO> actorMembership = membershipRepository.getMembershipByUserIdAndUnitId(conn,
					actorUserId, unitId);

			if (actorMembership.isEmpty())
				throw new Exception("현재 작업자는 해당 유닛의 이용자가 아닙니다.");
			DMembershipDTO actorMembershipObject = actorMembership.get();

			// TODO penalizedMembershipId와 processorMembershipId가 같은 그룹에 속한지 확인
			if (membershipService.isContainsSameUnit(conn, penalizedMembershipId,
					actorMembershipObject.getMembershipId()) == false)
				throw new Exception("이 관리 유닛에 해당하는 멤버만 제한할 수 있습니다.");

			// TODO processorMembershipId가 관리자인지 확인
			if (membershipService.isAdminByUserId(conn, actorUserId, unitId) == false)
				throw new Exception("요청자가 관리자가 아닙니다.");

			long index = penaltyRepository.addPenalty(conn, pointDelta, reason, penalizedMembershipId,
					actorMembershipObject.getMembershipId(), loanId);

			return index;

		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		} 

	}
	public long addPenaltyPoint(long pointDelta, String reason, long penalizedMembershipId, long actorUserId,
			Long loanId) throws Exception {
		
		Connection conn = null;
		try {
			conn = this.getConnection();
			long result= addPenaltyPoint(conn, pointDelta, reason, penalizedMembershipId, actorUserId, loanId);


			this.commit(conn);
			return result;
			
			
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	
	}


	/***
	 * 대상 사용자 계정의 벌점 기록을 모두 가져옵니다.
	 * 
	 * @param penalizedMemebershipId
	 * @return
	 * @throws Exception
	 */
	private List<DPenaltyDTO> listPenalty(Connection conn, long actorUserId, long unitId) throws Exception {
	
		try {

			Optional<DMembershipDTO> actorMembership = membershipRepository.getMembershipByUserIdAndUnitId(conn,
					actorUserId, unitId);

			if (actorMembership.isEmpty())
				throw new Exception("현재 작업자는 해당 유닛의 이용자가 아닙니다.");
			DMembershipDTO actorMembershipObject = actorMembership.get();

			List<DPenaltyDTO> result = penaltyRepository.listPenalty(conn, actorMembershipObject.getMembershipId());

			return result;

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new Exception("Internal Server Error : " + e.getMessage());

		}
	}
	
	public List<DPenaltyDTO> listPenalty(long actorUserId, long unitId) throws Exception {
		
		Connection conn = null;
		try {
			conn = this.getConnection();
			return listPenalty(conn, actorUserId, unitId);

		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

		
	}

	/**
	 * 대상 관리 유닛에 존재하는 벌점 기록을 모두 가져옵니다.
	 * 
	 * @param actorMembershipId 이 작업을 수행하는 멤버 고유 번호
	 * @param unitId            대상 유닛
	 * @return
	 * @throws Exception
	 */
	private List<DPenaltyDTO> listPenaltyByManagementUnitId(Connection conn, long actorUserId, long unitId) throws Exception {

		try {


			Optional<DMembershipDTO> actorMembership = membershipRepository.getMembershipByUserIdAndUnitId(conn,
					actorUserId, unitId);

			if (actorMembership.isEmpty())
				throw new Exception("현재 작업자는 해당 유닛의 이용자가 아닙니다.");
			DMembershipDTO actorMembershipObject = actorMembership.get();

			// TODO actorMembershipId가 관리자인지 확인
			if (membershipService.isAdminByUserId(conn, actorUserId, unitId) == false)
				throw new Exception("요청자가 관리자가 아닙니다.");

			List<DPenaltyDTO> result = penaltyRepository.listPenaltyByManagementUnitId(conn, unitId);

			return result;
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new Exception("Internal Server Error : " + e.getMessage());
		} 
	}
	
	public List<DPenaltyDTO> listPenaltyByManagementUnitId(long actorUserId, long unitId) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			return listPenaltyByManagementUnitId(conn, actorUserId, unitId);

		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

		
		
	}
	
	

}
