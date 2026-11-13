package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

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

			if (location == null)
				location = "위치 없음";

			if (name == null)
				name = "알 수 없는 자";

			if (description == null)
				description = "설명 없음";

			if (resourceType == null)
				resourceType = "SPACE";

			if ((resourceType.equalsIgnoreCase("SPACE") || resourceType.equalsIgnoreCase("EQUIPMENT")) == false)
				throw new Exception("ResourceType이 잘못 되었습니다.");

			// TODO
			// 대상 관리 유닛이 존재하는지 확인
			if (unitRepository.exists(conn, unitId) == false)
				throw new Exception("대상 관리 유닛이 존재하지 않습니다.");

			// TODO
			// actorMembershipId가 해당 그룹의 관리자인지 확인
			if (membershipService.isAdminByUserId(conn,actorUserId, unitId) == false)
				throw new Exception("관리자만 작업을 수행할 수 있습니다.");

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
}
