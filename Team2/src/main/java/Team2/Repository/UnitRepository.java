package Team2.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DUnitDTO;
import Team2.Global.DatabasePool;

/**
 * 
 * 관리자 부분 - 관리유닛 생성/목록 조회 (생성자를 해당 유닛의 ADMIN 멤버십으로 자동 등록) - 공용자원 등록/목록 조회 - 벌점
 * 부여 - 이용 제한 설정 - 공지사항 작성( DML DELETE 이용을위해 공지사항 삭제 추가) 쿼리:Q2, Q4, Q6, Q9, Q10
 * 
 */

public class UnitRepository extends RepositoryBase {

	public UnitRepository() {
		// TODO Auto-generated constructor stub
	}

	DUnitDTO mapUnitDTO(ResultSet rs) throws SQLException {

		try {

			Timestamp createdAtTS = rs.getTimestamp("Created_at");

			LocalDateTime createdAt = createdAtTS == null ? null : createdAtTS.toLocalDateTime();

			return new DUnitDTO(rs.getLong("Unit_id"), rs.getString("Name"), rs.getString("Description"), createdAt,
					rs.getString("Unit_status"), rs.getString("Invite_code"), rs.getLong("Creator_user_id"));
		} catch (Exception ea) {
			throw new SQLException("내부 처리 오류입니다.");
		}
	}

	/***
	 * 관리 유닛 생성
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public long createUnit(Connection conn, long userID, String unitName, String description, String inviteCode)
			throws SQLException {
		try (PreparedStatement st = conn.prepareStatement(
				"insert into MANAGEMENT_UNIT (Name, Description, Invite_code, Creator_user_id) VALUES (?,?,?,?)",
				new String[] { "Unit_id" })) {
			st.setString(1, unitName);
			st.setString(2, description);
			st.setString(3, inviteCode);
			st.setLong(4, userID);

			st.executeUpdate();

			try (ResultSet rs = st.getGeneratedKeys()) {
				if (rs.next())
					return rs.getLong(1);
			}
		}
		throw new SQLException("새 관리 유닛 생성 쿼리에 실패했습니다.");
	}

	/***
	 * 모든 관리 유닛 목록 조회
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public List<DUnitDTO> listUnit(Connection conn) throws SQLException {

		List<DUnitDTO> units = new LinkedList<DUnitDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT Unit_id, Name, Description, Created_at, Unit_status,  Invite_code, Creator_user_id FROM MANAGEMENT_UNIT ORDER BY Unit_id")) {
//		st.setString(1, unitName);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					units.add(mapUnitDTO(rs));
				}
			}
		}

		return units;
	}

	/***
	 * 특정 아이디인 유닛 목록 가져오기
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public List<DUnitDTO> listUnitsByUserId(Connection conn, long userId) throws SQLException {

		List<DUnitDTO> units = new LinkedList<DUnitDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT U.Unit_id, U.Name, U.Description, U.Created_at, U.Unit_status,  U.Invite_code, U.Creator_user_id FROM MANAGEMENT_UNIT U JOIN MEMBERSHIP M ON U.Unit_id = M.Management_unit_id WHERE M.User_id = ? ORDER BY Unit_id")) {
			st.setLong(1, userId);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					units.add(mapUnitDTO(rs));
				}
			}
		}

		return units;
	}

//	/***
//	 * 단일 유닛을 하나 가져옵니다.
//	 * @param conn
//	 * @param unitId
//	 * @return
//	 * @throws SQLException
//	 */
//	public Optional<DUnitDTO> getUnit(Connection conn,int unitId) throws SQLException{
//
//		PreparedStatement st = conn.prepareStatement("SELECT Unit_id, Name, Description, Created_at, Unit_status,  Invite_code, Creator_user_id FROM MANAGEMENT_UNIT WHERE Unit_id = ?");
//		st.getLong(1, unitId);
//
//		
//		ResultSet rs = st.executeQuery();
//		
//		if(rs.next()) 
//			return Optional.of(new DUnitDTO(
//					rs.getLong(1),
//					rs.getString(2),
//					rs.getString(3),
//					rs.getTimestamp(4),
//					rs.getString(5),
//					rs.getString(6),
//					rs.getLong(7)
//					));
//		
//		
//		return Optional.empty();
//		
//		
//	}
//	

	private static final String FIND_UNIT_BY_ID_SQL = "SELECT Unit_id, Name, Description, Created_at, Unit_status,  Invite_code, Creator_user_id FROM MANAGEMENT_UNIT WHERE Unit_id = ?";
	private static final String LOCK_ACTIVE_UNIT_BY_ID_SQL =
			"SELECT Unit_id FROM MANAGEMENT_UNIT WHERE Unit_id = ? AND Unit_status = 'ACTIVE' FOR UPDATE";

	/***
	 * 단일 유닛을 하나 가져옵니다.
	 * 
	 * @param conn
	 * @param unitId
	 * @return
	 * @throws SQLException
	 */
	public Optional<DUnitDTO> findUnitById(Connection conn, long unitId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(FIND_UNIT_BY_ID_SQL)) {
			statement.setLong(1, unitId);

			try (ResultSet resultSet = statement.executeQuery()) {
				if (!resultSet.next()) {
					return Optional.empty();
				}

				return Optional.of(mapUnitDTO(resultSet));
			}
		}
	}

	/**
	 * Unit 단위의 관리자 변경을 직렬화하기 위해 ACTIVE Unit 행을 잠근다.
	 */
	public boolean lockActiveUnitById(Connection conn, long unitId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(LOCK_ACTIVE_UNIT_BY_ID_SQL)) {
			statement.setLong(1, unitId);
			try (ResultSet resultSet = statement.executeQuery()) {
				return resultSet.next();
			}
		}
	}

	/**
	 * 유닛이 존재하는지 boolean을 반환합니다.
	 * 
	 * @param conn
	 * @param unitId
	 * @return
	 * @throws SQLException
	 */
	public boolean exists(Connection conn, long unitId) throws SQLException {
		return findUnitById(conn, unitId).isEmpty() ? false : true;
	}

}
