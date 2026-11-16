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

	/***
	 * 새 유닛을 생성합니다.
	 * 
	 * @param userID
	 * @param unitName
	 * @param description
	 * @param inviteCode  초대 코드가 null이면 랜덤 난수로 생성합니다.
	 * @throws Exception
	 */
	private String createUnit(Connection conn, long userID, String unitName, String description, String inviteCode)
			throws Exception {

		if (inviteCode == null)
			inviteCode = "" + String.format("%06d", (int) (Math.random() * 1000000));

		if (description == null)
			description = "일반 생성된 관리 유닛 입니다.";

		if (unitName == null)
			unitName = "Untitled";

		// TODO
		// 존재하는 유저 계정인지 가져오기
		// if

		try {
			long index = unitRepository.createUnit(conn, userID, unitName, description, inviteCode);
			
			// TODO 멤버십으로 등록하기
			long membershipId = membershipRepository.insertMembership(conn, userID, index,"ADMIN");
			if(membershipId<0) {
				throw new Exception("System Internal Error : 사용자 가입에 실패 했습니다.");
			}

			return "Unit " + index + " - Code : " + inviteCode;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			throw new Exception("System Internal Error : " + e.getMessage());
		}

	}

	public String createUnit(long userID, String unitName, String description, String inviteCode) throws Exception {
		// TODO
		Connection conn = null;
		try {
			conn = this.getConnection();
			String result= createUnit(conn, userID, unitName, description, inviteCode);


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

}
