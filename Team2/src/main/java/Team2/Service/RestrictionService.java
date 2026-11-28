package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DResourceDTO;
import Team2.DTO.DRestrictionDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.MembershipRepository;
import Team2.Repository.RestrictionRepository;

public class RestrictionService extends ServiceBase {

	private final RestrictionRepository restrictionRepository;
	private final MembershipService membershipService;
	private final MembershipRepository membershipRepository;

	public RestrictionService(DatabasePool dbPool, RestrictionRepository restrictionRepository,
			MembershipService membershipService, MembershipRepository membershipRepository) {
		super(dbPool);

		this.membershipService = membershipService;
		this.restrictionRepository = restrictionRepository;
		this.membershipRepository = membershipRepository;
	}

	/***
	 * 새 제한을 추가합니다. 이미 유효한 제한이 있는 경우 제한할 수 없습니다. 제한 완료시 해당 인덱스를 반환합니다.
	 * 
	 * @param unbanAt
	 * @param reasons
	 * @param restrictedMembershipId
	 * @param grantorMembershipId
	 * @return
	 * @throws Exception
	 */
	private long addRestriction(Connection conn, LocalDateTime unbanAt, String reasons, long restrictedMembershipId,
			long actorUserId) throws Exception {

		try {

			// TODO restrictedMembershipId가 속하는 유닛 ID가져오기
			long unitId = membershipService.getUnitIdByMembershipId(conn, restrictedMembershipId);

			Optional<DMembershipDTO> actorMembership = membershipRepository.getMembershipByUserIdAndUnitId(conn,
					actorUserId, unitId);

			if (actorMembership.isEmpty())
				throw new Exception("현재 작업자는 해당 유닛의 이용자가 아닙니다.");
			DMembershipDTO actorMembershipObject = actorMembership.get();

			// TODO restrictedMembershipId와 grantorMembershipId가 같은 그룹에 속한지 확인
			if (membershipService.isContainsSameUnit(conn, restrictedMembershipId,
					actorMembershipObject.getMembershipId()) == false)
				throw new Exception("이 관리 유닛에 해당하는 멤버만 제한할 수 있습니다.");

			// TODO grantorMembershipId가 관리자인지 확인
			if (membershipService.isAdminByUserId(conn, actorUserId, unitId) == false)
				throw new Exception("요청자가 관리자가 아닙니다.");

			// TODO 이미 restrictedMembershipId가 제한되어 있는지 확인
			if (isRestriction(conn, restrictedMembershipId))
				throw new Exception("이미 제한된 사용자 입니다.");

			int index = restrictionRepository.addRestriction(conn, unbanAt, reasons, restrictedMembershipId,
					actorMembershipObject.getMembershipId());

			return index;
		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public long addRestriction(LocalDateTime unbanAt, String reasons, long restrictedMembershipId, long actorUserId)
			throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			long result = addRestriction(conn, unbanAt, reasons, restrictedMembershipId, actorUserId);

			this.commit(conn);
			return result;
		} catch (Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
	}

	private Optional<DRestrictionDTO> getRestrictionByMembershipId(Connection conn, long restrictedMembershipId)
			throws Exception {
		// TODO

		Optional<DRestrictionDTO> restriction;
		restriction = restrictionRepository.getRestrictionByRestrictedMembershipId(conn, restrictedMembershipId);

		return restriction;
	}

	public Optional<DRestrictionDTO> getRestrictionByMembershipId(long restrictedMembershipId) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			return getRestrictionByMembershipId(conn, restrictedMembershipId);

		} catch (Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 해당 멤버십 아이디를 대상으로 하는 제한 사항이 있는지 조회하고 날짜를 검사합니다. 제한 된 경우 true를 반환합니다.
	 * 
	 * @param restrictedMembershipId
	 * @return
	 * @throws Exception
	 */
	private boolean isRestriction(Connection conn, long restrictedMembershipId) throws Exception {
		// TODO

		Optional<DRestrictionDTO> restriction;
		restriction = restrictionRepository.getRestrictionByRestrictedMembershipId(conn, restrictedMembershipId);

		if (restriction.isEmpty())
			return false;

		LocalDateTime unbanAt = restriction.get().getUnbanAt();

		if (!unbanAt.isAfter(LocalDateTime.now())) {
			// 이미 언밴 날짜가 지난 경우
			return false;

		}
		// 등록이 되어 있는데 날짜가 유효하면

		return true;
	}

	public boolean isRestriction(long restrictedMembershipId) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			return isRestriction(conn, restrictedMembershipId);

		} catch (Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
	}

	/***
	 * 해당하는 제한 멤버십이 존재하는 경우 제거합니다.
	 * 
	 * 영향을 받은 행 개수를 반환합니다.
	 * 
	 * @param restrictedMembershipId
	 * @param grantorMembershipId
	 * @return
	 * @throws Exception
	 */
	private int deleteRestriction(Connection conn, long restrictedMembershipId, long actorUserId) throws Exception {
		// TODO

		try {

			// TODO restrictedMembershipId가 속하는 유닛 ID가져오기
			long unitId = membershipService.getUnitIdByMembershipId(conn, restrictedMembershipId);

			Optional<DMembershipDTO> actorMembership = membershipRepository.getMembershipByUserIdAndUnitId(conn,
					actorUserId, unitId);

			if (actorMembership.isEmpty())
				throw new Exception("현재 작업자는 해당 유닛의 이용자가 아닙니다.");
			DMembershipDTO actorMembershipObject = actorMembership.get();

			// TODO restrictedMembershipId와 grantorMembershipId가 같은 그룹에 속한지 확인
			if (membershipService.isContainsSameUnit(conn, restrictedMembershipId,
					actorMembershipObject.getMembershipId()) == false)
				throw new Exception("이 관리 유닛에 해당하는 멤버만 제한할 수 있습니다.");

			// TODO grantorMembershipId가 관리자인지 확인
			if (membershipService.isAdminByUserId(conn, actorUserId, unitId) == false)
				throw new Exception("요청자가 관리자가 아닙니다.");

			if (this.isRestriction(conn, restrictedMembershipId) == false)
				return 0;

			int rows = restrictionRepository.delRestriction(conn, restrictedMembershipId);

			return rows;

		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public int deleteRestriction(long restrictedMembershipId, long actorUserId) throws Exception {
		// TODO
		Connection conn = null;
		try {
			conn = this.getConnection();
			int result = deleteRestriction(conn, restrictedMembershipId, actorUserId);

			this.commit(conn);
			return result;

		} catch (Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
	}
}
