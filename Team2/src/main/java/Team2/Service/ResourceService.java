package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import Team2.DTO.DResourceDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.MembershipRepository;
import Team2.Repository.ResourceRepository;
import Team2.Repository.UnitRepository;

public class ResourceService extends ServiceBase {

	private final UnitRepository unitRepository;
	private final MembershipRepository membershipRepository;
	private final ResourceRepository resourceRepository;
	private final MembershipService membershipService;

	public ResourceService(DatabasePool dbPool, MembershipService membershipService, UnitRepository unitRepository,
			MembershipRepository membershipRepository, ResourceRepository resourceRepository) {
		super(dbPool);

		this.membershipService = membershipService;
		this.unitRepository = unitRepository;
		this.membershipRepository = membershipRepository;
		this.resourceRepository = resourceRepository;
	}

	/***
	 * 자원을 추가합니다.
	 * 
	 * @param actorUserId 작업을 수행하는 사용자의 실제 아이디
	 * @param unitId
	 * @param location
	 * @param name
	 * @param description
	 * @param resourceType
	 * @throws Exception
	 */
	private long addResource(Connection conn, long actorUserId, long unitId, String location, String name, String description,
			String resourceType) throws Exception {

		try {
			validateIds(actorUserId, unitId);
			location = requireText(location, "위치");
			name = requireText(name, "자원 이름");
			description = normalizeOptionalText(description);
			resourceType = requireText(resourceType, "자원 종류").toUpperCase(Locale.ROOT);

			if (!resourceType.equals("SPACE") && !resourceType.equals("EQUIPMENT"))
				throw new IllegalArgumentException("자원 종류는 SPACE 또는 EQUIPMENT여야 합니다.");

			if (!unitRepository.exists(conn, unitId))
				throw new IllegalStateException("ACTIVE 상태의 Unit이 아닙니다.");

			if (!membershipRepository.existsActiveMembership(conn, actorUserId, unitId)
					|| !membershipService.isAdminByUserId(conn, actorUserId, unitId))
				throw new SecurityException("해당 Unit의 ACTIVE ADMIN만 자원을 등록할 수 있습니다.");

			return this.resourceRepository.addResource(conn, unitId, location, name, description, resourceType);
		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		} 
	}


	public long addResource(long actorUserId, long unitId, String location, String name, String description,
			String resourceType) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			long result = addResource(conn, actorUserId, unitId, location, name, description, resourceType);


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
	 * 특정 관리 유닛 내에 존재하는 자원 목록을 모두 가져옵니다.
	 * 
	 * @param unitId
	 * @return
	 * @throws Exception
	 */
	private List<DResourceDTO> listResources(Connection conn, long unitId) throws Exception {
		// unitId가 존재하는지 검증 안해도 되는 이유 -> 어차피 list 0개 반환
	
		try {

			return this.resourceRepository.listResources(conn, unitId);
		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		} 
	}
	public List<DResourceDTO> listResources(long unitId) throws Exception {
		// unitId가 존재하는지 검증 안해도 되는 이유 -> 어차피 list 0개 반환

		Connection conn = null;
		try {
			conn = this.getConnection();
			return listResources(conn, unitId);

		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 해당 Unit의 ACTIVE 회원에게만 자원 목록을 제공한다.
	 */
	public List<DResourceDTO> listResources(long actorUserId, long unitId) throws Exception {
		validateIds(actorUserId, unitId);

		Connection conn = null;
		try {
			conn = this.getConnection();
			if (!membershipRepository.existsActiveMembership(conn, actorUserId, unitId)) {
				throw new SecurityException("해당 Unit의 ACTIVE 회원만 자원을 조회할 수 있습니다.");
			}
			return listResources(conn, unitId);
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 사용자·멤버십·Unit이 모두 ACTIVE인 ADMIN인지 확인한다.
	 */
	public boolean isActiveAdmin(long actorUserId, long unitId) throws Exception {
		validateIds(actorUserId, unitId);

		Connection conn = null;
		try {
			conn = this.getConnection();
			return membershipRepository.existsActiveMembership(conn, actorUserId, unitId)
					&& membershipService.isAdminByUserId(conn, actorUserId, unitId);
		} finally {
			this.freeConnection(conn);
		}
	}

	/**
	 * 진행 중인 대여·유효한 예약이 없는 자원을 UNAVAILABLE 상태로 변경한다.
	 */
	public void deleteResource(long actorUserId, long unitId, long resourceId) throws Exception {
		validateIds(actorUserId, unitId);
		if (resourceId <= 0) {
			throw new IllegalArgumentException("Resource ID는 1 이상이어야 합니다.");
		}

		Connection conn = null;
		try {
			conn = this.getConnection();
			if (!unitRepository.lockActiveUnitById(conn, unitId)) {
				throw new IllegalStateException("ACTIVE 상태의 Unit이 아닙니다.");
			}
			if (!membershipRepository.existsActiveMembership(conn, actorUserId, unitId)
					|| !membershipService.isAdminByUserId(conn, actorUserId, unitId)) {
				throw new SecurityException("해당 Unit의 ACTIVE ADMIN만 자원을 삭제할 수 있습니다.");
			}

			DResourceDTO resource = resourceRepository.findResourceByIdForUpdate(conn, resourceId)
					.orElseThrow(() -> new IllegalStateException("존재하지 않는 Resource입니다."));
			if (resource.getManagementUnitId() != unitId) {
				throw new SecurityException("해당 Unit의 Resource가 아닙니다.");
			}
			if ("UNAVAILABLE".equals(resource.getResourceStatus())) {
				throw new IllegalStateException("이미 삭제된 Resource입니다.");
			}
			if (!"AVAILABLE".equals(resource.getResourceStatus())
					&& !"MAINTENANCE".equals(resource.getResourceStatus())) {
				throw new IllegalStateException("현재 상태에서는 Resource를 삭제할 수 없습니다.");
			}
			if (resourceRepository.existsActiveLoan(conn, resourceId)) {
				throw new IllegalStateException("진행 중인 대여가 있어 Resource를 삭제할 수 없습니다.");
			}
			if (resourceRepository.existsValidReservation(conn, resourceId)) {
				throw new IllegalStateException("유효한 예약이 있어 Resource를 삭제할 수 없습니다.");
			}

			int affectedRows = resourceRepository.disableResource(conn, resourceId, unitId);
			if (affectedRows != 1) {
				throw new IllegalStateException("Resource 상태가 변경되어 삭제하지 못했습니다.");
			}
			this.commit(conn);
		} catch (Exception exception) {
			if (conn != null) {
				this.rollback(conn);
			}
			throw exception;
		} finally {
			if (conn != null) {
				this.freeConnection(conn);
			}
		}
	}

	private void validateIds(long actorUserId, long unitId) {
		if (actorUserId <= 0 || unitId <= 0) {
			throw new IllegalArgumentException("사용자 ID와 Unit ID는 1 이상이어야 합니다.");
		}
	}

	private String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + "을(를) 입력해 주세요.");
		}
		return value.trim();
	}

	private String normalizeOptionalText(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
