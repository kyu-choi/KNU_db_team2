package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DUnitDTO;
import Team2.DTO.DUserDTO;
import Team2.Exception.DuplicateMembershipException;
import Team2.Global.DatabasePool;
import Team2.Repository.MembershipRepository;
import Team2.Repository.UnitRepository;
import Team2.Repository.UserRepository;

public class MembershipService extends ServiceBase {

	private static final String ACTIVE = "ACTIVE";
	private static final String WITHDRAWN = "WITHDRAWN";
	private static final int ORACLE_UNIQUE_CONSTRAINT_ERROR = 1;
	private static final String MEMBERSHIP_USER_UNIT_CONSTRAINT = "UQ_MEMBERSHIP_USER_UNIT";

	private final UserRepository userRepository;
	private final UnitRepository unitRepository;
	private final MembershipRepository membershipRepository;

	public MembershipService(DatabasePool dbPool, UserRepository userRepository, UnitRepository unitRepository,
			MembershipRepository membershipRepository) {
		super(dbPool);

		this.userRepository = Objects.requireNonNull(userRepository, "userRepository는 null일 수 없습니다.");
		this.unitRepository = Objects.requireNonNull(unitRepository, "unitRepository는 null일 수 없습니다.");
		this.membershipRepository = Objects.requireNonNull(membershipRepository, "membershipRepository는 null일 수 없습니다.");
	}

	/**
	 * 해당 고유 번호의 멤버가 해당 유닛의 관리자인지 확인합니다.
	 * 
	 * 팀원분 코드로 생각해보니.. UI 입장에서는 멤버십 아이디를 처리하고 있어서는 안돼서 일단 Deprecated... 후 전체 수정
	 * 
	 * @param actorMembershipId
	 * @param managementUnitId
	 * @return
	 * @throws Exception
	 */
	@Deprecated
	private boolean isAdmin(Connection conn, long actorMembershipId, long managementUnitId) throws Exception {

		try {

			return membershipRepository.isAdmin(conn, actorMembershipId, managementUnitId);
		} catch (SQLException e) {

			throw new Exception("Internal Server Error : " + e.getMessage());
		}
	}

	@Deprecated
	public boolean isAdmin(long actorMembershipId, long managementUnitId) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			return isAdmin(conn, actorMembershipId, managementUnitId);

		} catch (Exception e) {
			throw e;
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 해당 고유 번호의 멤버가 해당 유닛의 관리자인지 확인합니다.
	 * 
	 * @param actorMembershipId
	 * @param managementUnitId
	 * @return
	 * @throws Exception
	 */
	protected boolean isAdminByUserId(Connection conn, long actorUserId, long managementUnitId) throws Exception {
		try {

			return membershipRepository.isAdminByUserId(conn, actorUserId, managementUnitId);
		} catch (SQLException e) {

			throw new Exception("Internal Server Error : " + e.getMessage());
		}
	}

	public boolean isAdminByUserId(long actorUserId, long managementUnitId) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			return isAdminByUserId(conn, actorUserId, managementUnitId);

		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 해당 고유 번호의 멤버가 해당 유닛에 소속되어 있는, 멤버인지 확인합니다.
	 * 
	 * 팀원분 코드로 생각해보니.. UI 입장에서는 멤버십 아이디를 처리하고 있어서는 안돼서 일단 Deprecated... 후 전체 수정
	 * 
	 * @param actorMembershipId
	 * @param managementUnitId
	 * @return
	 * @throws Exception
	 */
	@Deprecated
	private boolean isUser(Connection conn, long actorMembershipId, long managementUnitId) throws Exception {

		try {

			return membershipRepository.isUser(conn, actorMembershipId, managementUnitId);
		} catch (SQLException e) {

			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	@Deprecated
	public boolean isUser(long actorMembershipId, long managementUnitId) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			return isUser(conn, actorMembershipId, managementUnitId);

		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 어느 한 유저의 ID(Account)가 해당 관리 유닛에 속해있는지 확인합니다.
	 * 
	 * @param userId
	 * @param managementUnitId
	 * @return
	 * @throws Exception
	 */
	private boolean isUserByUserId(Connection conn, long userId, long managementUnitId) throws Exception {

		try {
			return membershipRepository.isUserByUserId(conn, userId, managementUnitId);
		} catch (SQLException e) {

			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public boolean isUserByUserId(long userId, long managementUnitId) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			return isUserByUserId(conn, userId, managementUnitId);

		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 두 멤버십 고유 번호가 같은 관리 유닛에 속해있는지 확인합니다.
	 * 
	 * @param membershipId1
	 * @param membershipId2
	 * @return
	 * @throws Exception
	 */
	protected boolean isContainsSameUnit(Connection conn, long membershipId1, long membershipId2) throws Exception {

		try {
			return membershipRepository.isSameUnit(conn, membershipId1, membershipId2);
		} catch (SQLException e) {

			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public boolean isContainsSameUnit(long membershipId1, long membershipId2) throws Exception {
		Connection conn = null;
		try {
			return isContainsSameUnit(conn, membershipId1, membershipId2);
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 멤버십 고유 번호에 해당하는 관리 유닛 ID를 가져옵니다.
	 * 
	 * @param membershipId
	 * @return
	 * @throws Exception
	 */
	protected long getUnitIdByMembershipId(Connection conn, long membershipId) throws Exception {

		try {
			Optional<DMembershipDTO> membership = membershipRepository.getMembership(conn, membershipId);
			if (membership.isEmpty())
				throw new Exception("MembershipId는 존재하지 않습니다.");

			DMembershipDTO dmem = membership.get();
			return dmem.getManagementUnitId();

		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());

		}
	}

	public long getUnitIdByMembershipId(long membershipId) throws Exception {
		Connection conn = null;
		try {
			return getUnitIdByMembershipId(conn, membershipId);

		} finally {
			this.freeConnection(conn);
		}

	}

	/**
	 * 특정 사용자 아이디가 속해있는 특정 그룹의 멤버십 정보를 가져옵니다.
	 * 
	 * @param userId
	 * @param unitId
	 * @return
	 * @throws Exception
	 */
	private Optional<DMembershipDTO> getMembershipByUserIdAndUnitId(Connection conn, long userId, long unitId)
			throws Exception {

		try {
			return membershipRepository.getMembershipByUserIdAndUnitId(conn, userId, unitId);

		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public Optional<DMembershipDTO> getMembershipByUserIdAndUnitId(long userId, long unitId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			return getMembershipByUserIdAndUnitId(conn, userId, unitId);
		} finally {
			this.freeConnection(conn);
		}

	}

	/**
	 * 특정 사용자 아이디(Account)가 가입한 모든 유닛 멤버십(가입 정보)를 가져옵니다.
	 * 
	 * @param userId
	 * @return
	 * @throws Exception
	 */
	private List<DMembershipDTO> listMembershipsByUserId(Connection conn, long userId) throws Exception {

		// userId가 존재하는지 검증 안해도 되는 이유 -> 어차피 list 0개 반환

		try {
			return this.membershipRepository.listMembershipsByUserId(conn, userId);
		} catch (SQLException e) {

			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public List<DMembershipDTO> listMembershipsByUserId(long userId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			return listMembershipsByUserId(conn, userId);
		} finally {
			this.freeConnection(conn);
		}

	}

	/**
	 * 특정 관리 유닛에 참여중인 모든 멤버십 정보를 가져옵니다.
	 * 
	 * @param unitId
	 * @return
	 * @throws Exception
	 */
	private List<DMembershipDTO> listMembershipsByUnitId(Connection conn, long unitId) throws Exception {

		// userId가 존재하는지 검증 안해도 되는 이유 -> 어차피 list 0개 반환

		try {
			return this.membershipRepository.listMembershipsByUnitId(conn, unitId);
		} catch (SQLException e) {

			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public List<DMembershipDTO> listMembershipsByUnitId(long unitId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			return listMembershipsByUnitId(conn, unitId);
		} finally {
			this.freeConnection(conn);
		}

	}

	/**
	 * 해당 Unit의 ACTIVE 회원만 조회한다. 요청자도 같은 Unit의 ACTIVE 회원이어야 한다.
	 */
	public List<DMembershipDTO> listActiveMembershipsByUnitId(long requesterUserId, long unitId) throws Exception {
		validateIds(requesterUserId, unitId);

		Connection conn = null;
		try {
			conn = this.getConnection();
			if (!membershipRepository.existsActiveMembership(conn, requesterUserId, unitId)) {
				throw new SecurityException("Unit 회원만 회원 목록을 조회할 수 있습니다.");
			}
			return membershipRepository.listActiveMembershipsByUnitId(conn, unitId);
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 본인의 ACTIVE 멤버십을 WITHDRAWN으로 변경한다. ADMIN은 다른 ACTIVE ADMIN이 있을 때만 탈퇴할 수 있다.
	 */
	public void leaveUnit(long userId, long unitId) throws Exception {
		validateIds(userId, unitId);

		Connection conn = null;
		try {
			conn = this.getConnection();
			DMembershipDTO current = membershipRepository.findByUserAndUnit(conn, userId, unitId)
					.orElseThrow(() -> new IllegalStateException("해당 Unit의 회원이 아닙니다."));
			if (!ACTIVE.equals(current.getMemberStatus())) {
				throw new IllegalStateException("ACTIVE 회원만 탈퇴할 수 있습니다.");
			}

			DMembershipDTO lockedMembership;
			if ("ADMIN".equals(current.getMemberRole())) {
				if (!unitRepository.lockActiveUnitById(conn, unitId)) {
					throw new IllegalStateException("ACTIVE 상태의 Unit에서만 탈퇴할 수 있습니다.");
				}
				List<DMembershipDTO> activeAdmins = membershipRepository.lockActiveAdminsByUnitId(conn, unitId);
				lockedMembership = findMembershipByUserId(activeAdmins, userId)
						.orElseThrow(() -> new IllegalStateException("ACTIVE ADMIN 권한을 확인할 수 없습니다."));
				if (activeAdmins.size() <= 1) {
					throw new IllegalStateException("마지막 ACTIVE ADMIN은 탈퇴할 수 없습니다.");
				}
			} else if ("MEMBER".equals(current.getMemberRole())) {
				lockedMembership = membershipRepository.findActiveByUserAndUnitForUpdate(conn, userId, unitId)
						.orElseThrow(() -> new IllegalStateException("ACTIVE 회원만 탈퇴할 수 있습니다."));
			} else {
				throw new IllegalStateException("처리할 수 없는 회원 역할입니다.");
			}

			int affectedRows = membershipRepository.withdrawMembership(conn, lockedMembership.getMembershipId());
			if (affectedRows != 1) {
				throw new IllegalStateException("멤버십 상태가 변경되어 탈퇴하지 못했습니다.");
			}
			this.commit(conn);
		} catch (Exception exception) {
			if (conn != null) {
				this.rollback(conn);
			}
			throw exception;
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 같은 Unit의 ACTIVE ADMIN이 일반 ACTIVE MEMBER를 강퇴한다. ADMIN 및 자기 자신은 강퇴할 수 없다.
	 */
	public void kickMember(long actorUserId, long unitId, long targetUserId) throws Exception {
		validateIds(actorUserId, unitId);
		if (targetUserId <= 0) {
			throw new IllegalArgumentException("targetUserId는 1 이상이어야 합니다.");
		}
		if (actorUserId == targetUserId) {
			throw new IllegalStateException("자기 자신을 강퇴할 수 없습니다. 본인 탈퇴 기능을 사용하세요.");
		}

		Connection conn = null;
		try {
			conn = this.getConnection();
			if (!unitRepository.lockActiveUnitById(conn, unitId)) {
				throw new IllegalStateException("ACTIVE 상태의 Unit에서만 강퇴할 수 있습니다.");
			}
			List<DMembershipDTO> activeAdmins = membershipRepository.lockActiveAdminsByUnitId(conn, unitId);
			if (findMembershipByUserId(activeAdmins, actorUserId).isEmpty()) {
				throw new SecurityException("해당 Unit의 ACTIVE ADMIN만 강퇴할 수 있습니다.");
			}
			if (findMembershipByUserId(activeAdmins, targetUserId).isPresent()) {
				throw new IllegalStateException("ADMIN은 강퇴할 수 없습니다.");
			}

			DMembershipDTO target = membershipRepository
					.findActiveByUserAndUnitForUpdate(conn, targetUserId, unitId)
					.orElseThrow(() -> new IllegalStateException("대상은 해당 Unit의 ACTIVE 회원이 아닙니다."));
			if (!"MEMBER".equals(target.getMemberRole())) {
				throw new IllegalStateException("일반 MEMBER만 강퇴할 수 있습니다.");
			}

			int affectedRows = membershipRepository.withdrawMembership(conn, target.getMembershipId());
			if (affectedRows != 1) {
				throw new IllegalStateException("멤버십 상태가 변경되어 강퇴하지 못했습니다.");
			}
			this.commit(conn);
		} catch (Exception exception) {
			if (conn != null) {
				this.rollback(conn);
			}
			throw exception;
		} finally {
			this.freeConnection(conn);
		}
	}

	private Optional<DMembershipDTO> findMembershipByUserId(
			List<DMembershipDTO> memberships, long userId) {
		return memberships.stream()
				.filter(membership -> membership.getUserId() == userId)
				.findFirst();
	}

	//////////////////////////////////////////////////////////////////////////////

	/**
	 * 사용자를 유닛에 신규 가입시키거나 WITHDRAWN 멤버십을 MEMBER로 재활성화한다. Connection의 commit과
	 * rollback은 호출자가 담당한다.
	 * 
	 * @throws InterruptedException
	 */
	private long joinUnit(Connection conn, long userId, long unitId, String inviteCode)
			throws SQLException, InterruptedException {

		Objects.requireNonNull(conn, "conn은 null일 수 없습니다.");
		validateIds(userId, unitId);

		DUserDTO user = userRepository.findUserById(conn, userId)
				.orElseThrow(() -> new IllegalStateException("존재하지 않는 사용자입니다."));
		if (!ACTIVE.equals(user.getUserStatus())) {
			throw new IllegalStateException("ACTIVE 상태의 사용자만 참여할 수 있습니다.");
		}

		DUnitDTO unit = unitRepository.findUnitById(conn, unitId)
				.orElseThrow(() -> new IllegalStateException("존재하지 않는 관리 유닛입니다."));
		if (!ACTIVE.equals(unit.getUnitStatus())) {
			throw new IllegalStateException("ACTIVE 상태의 유닛에만 참여할 수 있습니다.");
		}

		Optional<DMembershipDTO> existingMembership = membershipRepository.findByUserAndUnit(conn, userId, unitId);

		if (existingMembership.isPresent() && ACTIVE.equals(existingMembership.get().getMemberStatus())) {
			throw new IllegalStateException("이미 참여 중인 유닛입니다.");
		}

		validateInviteCode(unit.getInviteCode(), inviteCode);

		if (!existingMembership.isPresent()) {
			try {
				return membershipRepository.insertMembership(conn, userId, unitId);
			} catch (SQLException exception) {
				if (isDuplicateMembershipViolation(exception)) {
					throw new DuplicateMembershipException("이미 참여 중인 유닛입니다.", exception);
				}
				throw exception;
			}
		}

		DMembershipDTO membership = existingMembership.get();
		if (!WITHDRAWN.equals(membership.getMemberStatus())) {
			throw new IllegalStateException("처리할 수 없는 멤버십 상태입니다: " + membership.getMemberStatus());
		}

		int affectedRows = membershipRepository.reactivateMembership(conn, membership.getMembershipId());
		if (affectedRows != 1) {
			throw new IllegalStateException("멤버십 상태가 변경되어 재가입하지 못했습니다.");
		}
		return membership.getMembershipId();

	}

	public long joinUnit(long userId, long unitId, String inviteCode) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			long result =  joinUnit(conn, userId, unitId, inviteCode);

			this.commit(conn);
			return result;
			
		} catch (Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	}

	/**
	 * 저장된 초대코드가 있으면 입력 코드가 대소문자까지 정확히 일치해야 한다.
	 */
	public void validateInviteCode(String storedCode, String inputCode) {
		if (storedCode == null) {
			return;
		}
		if (!storedCode.equals(inputCode)) {
			throw new SecurityException("초대코드가 일치하지 않습니다.");
		}
	}

	private void validateIds(long userId, long unitId) {
		if (userId <= 0) {
			throw new IllegalArgumentException("userId는 1 이상이어야 합니다.");
		}
		if (unitId <= 0) {
			throw new IllegalArgumentException("unitId는 1 이상이어야 합니다.");
		}
	}

	/**
	 * Oracle 예외 체인에서 사용자-유닛 UNIQUE 제약조건 위반만 식별한다. 다른 ORA-00001은 일반 SQL 오류로 그대로
	 * 전달한다.
	 */
	private boolean isDuplicateMembershipViolation(SQLException exception) {
		SQLException current = exception;
		while (current != null) {
			String message = current.getMessage();
			boolean isUniqueViolation = current.getErrorCode() == ORACLE_UNIQUE_CONSTRAINT_ERROR;
			boolean isMembershipConstraint = message != null
					&& message.toUpperCase(Locale.ROOT).contains(MEMBERSHIP_USER_UNIT_CONSTRAINT);

			if (isUniqueViolation && isMembershipConstraint) {
				return true;
			}
			current = current.getNextException();
		}
		return false;
	}

}
