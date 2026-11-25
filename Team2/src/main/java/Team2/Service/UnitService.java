package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DUnitDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.MembershipRepository;
import Team2.Repository.UnitRepository;

public class UnitService extends ServiceBase {

	private final UnitRepository unitRepository;
	private final MembershipRepository membershipRepository;

	public UnitService(DatabasePool dbPool, UnitRepository unitRepository, MembershipRepository membershipRepository) {
		super(dbPool);
		this.unitRepository = unitRepository;
		this.membershipRepository = membershipRepository;
	}

	/**
	 * Unit과 생성자의 ADMIN 멤버십을 하나의 트랜잭션으로 생성하고 Unit_id를 반환한다.
	 * 공개 Unit은 inviteCode를 NULL로 저장하며, 비공개 Unit은 초대코드가 반드시 필요하다.
	 */
	public long createUnitAndReturnId(long userId, String unitName, String description,
			boolean privateUnit, String inviteCode) throws Exception {
		if (userId <= 0) {
			throw new IllegalArgumentException("userId는 1 이상이어야 합니다.");
		}

		String normalizedName = normalizeRequiredText(unitName, "Unit 이름");
		String normalizedDescription = normalizeDescription(description);
		String normalizedInviteCode = normalizeInviteCode(privateUnit, inviteCode);

		Connection conn = null;
		try {
			conn = this.getConnection();
			long unitId = unitRepository.createUnit(
					conn, userId, normalizedName, normalizedDescription, normalizedInviteCode);
			long membershipId = membershipRepository.insertMembership(conn, userId, unitId, "ADMIN");
			if (membershipId <= 0) {
				throw new IllegalStateException("생성자 ADMIN 멤버십 생성에 실패했습니다.");
			}

			this.commit(conn);
			return unitId;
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
	 * 기존 CUI 호출과의 호환성을 유지한다. 비어 있는 초대코드는 공개 Unit으로 처리한다.
	 */
	public String createUnit(long userId, String unitName, String description, String inviteCode) throws Exception {
		boolean privateUnit = inviteCode != null && !inviteCode.isBlank();
		long unitId = createUnitAndReturnId(userId, unitName, description, privateUnit, inviteCode);
		return privateUnit
				? "Unit " + unitId + " - Code : " + inviteCode.trim()
				: "Unit " + unitId + " - Public";
	}

	private String normalizeRequiredText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + "은 비어 있을 수 없습니다.");
		}
		return value.trim();
	}

	private String normalizeDescription(String description) {
		if (description == null || description.isBlank()) {
			return "일반 생성된 관리 유닛 입니다.";
		}
		return description.trim();
	}

	private String normalizeInviteCode(boolean privateUnit, String inviteCode) {
		if (!privateUnit) {
			return null;
		}
		return normalizeRequiredText(inviteCode, "비공개 Unit의 초대코드");
	}

	/***
	 * 존재하는 모든 유닛 목록을 가져옵니다.
	 * 
	 * @return
	 * @throws Exception
	 */
	private List<DUnitDTO> listUnits(Connection conn) throws Exception {

		List<DUnitDTO> listUnits = unitRepository.listUnit(conn);

		return listUnits;

	}

	public List<DUnitDTO> listUnits() throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			return listUnits(conn);
			
		} finally {
			this.freeConnection(conn);
		}
	}

	/***
	 * 해당 UserID가 가입한 모든 유닛 목록을 가져옵니다.
	 * 
	 * @return
	 * @throws Exception
	 */
	private List<DUnitDTO> listUnits(Connection conn, long userId) throws Exception {

		try {


			List<DUnitDTO> listUnits = unitRepository.listUnitsByUserId(conn, userId);

			return listUnits;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			throw new Exception("System Internal Error : " + e.getMessage());
		}

	}

	public List<DUnitDTO> listUnits(long userId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			return listUnits(conn,userId);
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * Unit_id로 관리 유닛의 기본 정보를 조회한다.
	 */
	public Optional<DUnitDTO> findUnitById(long unitId) throws Exception {
		if (unitId <= 0) {
			throw new IllegalArgumentException("unitId는 1 이상이어야 합니다.");
		}

		Connection conn = null;
		try {
			conn = this.getConnection();
			return unitRepository.findUnitById(conn, unitId);
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * ACTIVE ADMIN 권한과 진행 중인 대여·유효 예약을 확인한 뒤 Unit을 CLOSED로 변경한다.
	 */
	public void closeUnit(long userId, long unitId) throws Exception {
		if (userId <= 0 || unitId <= 0) {
			throw new IllegalArgumentException("userId와 unitId는 1 이상이어야 합니다.");
		}

		Connection conn = null;
		try {
			conn = this.getConnection();
			if (!unitRepository.lockActiveUnitById(conn, unitId)) {
				throw new IllegalStateException("존재하지 않거나 ACTIVE 상태가 아닌 Unit입니다.");
			}
			if (!membershipRepository.existsActiveMembership(conn, userId, unitId)
					|| !membershipRepository.isAdminByUserId(conn, userId, unitId)) {
				throw new SecurityException("해당 Unit의 ACTIVE ADMIN만 삭제할 수 있습니다.");
			}
			if (unitRepository.existsActiveLoan(conn, unitId)) {
				throw new IllegalStateException("진행 중인 대여가 있어 Unit을 삭제할 수 없습니다.");
			}
			if (unitRepository.existsValidReservation(conn, unitId)) {
				throw new IllegalStateException("유효한 예약이 있어 Unit을 삭제할 수 없습니다.");
			}

			int affectedRows = unitRepository.closeActiveUnit(conn, unitId);
			if (affectedRows != 1) {
				throw new IllegalStateException("Unit 상태가 변경되어 삭제하지 못했습니다.");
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

}
