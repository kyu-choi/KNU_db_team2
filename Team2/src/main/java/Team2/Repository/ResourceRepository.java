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

import Team2.DTO.DResourceDTO;
import Team2.DTO.DUnitDTO;
import Team2.Global.DatabasePool;

public class ResourceRepository extends RepositoryBase {

	private static final String FIND_RESOURCE_BY_ID_SQL = "SELECT  Resource_id, Location, Name, Description, Resource_type, Resource_status, Management_unit_id "
			+ "FROM KNU_RESOURCE WHERE Resource_id = ?";

	private static final String LOCK_RESOURCE_BY_ID_SQL = FIND_RESOURCE_BY_ID_SQL + " FOR UPDATE";
	private static final String EXISTS_ACTIVE_LOAN_SQL = "SELECT 1 FROM LOAN L "
			+ "JOIN RESERVATION R ON R.Reservation_id = L.Reservation_id "
			+ "WHERE R.Resource_id = ? "
			+ "AND L.Return_status = 'NOT_RETURNED' AND L.Returned_at IS NULL "
			+ "FETCH FIRST 1 ROWS ONLY";
	private static final String EXISTS_VALID_RESERVATION_SQL = "SELECT 1 FROM RESERVATION R "
			+ "WHERE R.Resource_id = ? AND R.Reservation_status = 'CONFIRMED' "
			+ "AND R.End_at > CAST(SYSTIMESTAMP AT TIME ZONE 'Asia/Seoul' AS TIMESTAMP) "
			+ "AND NOT EXISTS (SELECT 1 FROM LOAN L WHERE L.Reservation_id = R.Reservation_id) "
			+ "FETCH FIRST 1 ROWS ONLY";
	private static final String DISABLE_RESOURCE_SQL = "UPDATE KNU_RESOURCE "
			+ "SET Resource_status = 'UNAVAILABLE' "
			+ "WHERE Resource_id = ? AND Management_unit_id = ? "
			+ "AND Resource_status IN ('AVAILABLE', 'MAINTENANCE')";

	public ResourceRepository() {
		// TODO Auto-generated constructor stub
	}

	DResourceDTO mapResourceDTO(ResultSet rs) throws SQLException {

		try {

			// Resource_id, Location, Name, Description, Resource_type, Resource_status,
			// Management_unit_id

			return new DResourceDTO(rs.getLong("Resource_id"), rs.getString("Location"), rs.getString("Name"),
					rs.getString("Description"), rs.getString("Resource_type"), rs.getString("Resource_status"),
					rs.getLong("Management_unit_id"));
		} catch (Exception ea) {
			throw new SQLException("내부 처리 오류입니다.");
		}
	}

	/***
	 * 공용 자원 등록
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public long addResource(Connection conn, long unitId, String location, String name, String description,
			String resourceType) throws SQLException {
		try (PreparedStatement st = conn.prepareStatement(
				"INSERT INTO KNU_RESOURCE (Management_unit_id, Location, Name, Description, Resource_type) VALUES (?,?,?,? ,?)",
				new String[] { "Resource_id" })) {
			st.setLong(1, unitId);
			st.setString(2, location);
			st.setString(3, name);
			st.setString(4, description);
			st.setString(5, resourceType);

			st.executeUpdate();

			try (ResultSet rs = st.getGeneratedKeys()) {
				if (rs.next())
					return rs.getLong(1);
			}

			throw new SQLException("새 리소스 생성 쿼리에 실패했습니다.");
		}
	}

	/***
	 * 특정 유닛에 대해 자원 목록 조회
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public List<DResourceDTO> listResources(Connection conn, long unitId) throws SQLException {

		List<DResourceDTO> resources = new LinkedList<DResourceDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT Resource_id, Location, Name, Description, Resource_type, Resource_status, Management_unit_id FROM KNU_RESOURCE WHERE Management_unit_id = ? AND Resource_status <> 'UNAVAILABLE' ORDER BY Resource_id")) {
//		st.setString(1, unitName);
			st.setLong(1, unitId);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					resources.add(mapResourceDTO(rs));
				}
			}
		}

		return resources;
	}

	///////////////////////////////////////////////////////

	public Optional<DResourceDTO> findResourceById(Connection conn, long resourceId) throws SQLException {
		return findResource(conn, resourceId, FIND_RESOURCE_BY_ID_SQL);
	}

	/**
	 * 예약 충돌 검사와 INSERT가 끝날 때까지 자원 행을 잠근다.
	 */
	public Optional<DResourceDTO> findResourceByIdForUpdate(Connection conn, long resourceId) throws SQLException {
		return findResource(conn, resourceId, LOCK_RESOURCE_BY_ID_SQL);
	}

	public boolean existsActiveLoan(Connection conn, long resourceId) throws SQLException {
		return existsByResourceId(conn, resourceId, EXISTS_ACTIVE_LOAN_SQL);
	}

	public boolean existsValidReservation(Connection conn, long resourceId) throws SQLException {
		return existsByResourceId(conn, resourceId, EXISTS_VALID_RESERVATION_SQL);
	}

	private boolean existsByResourceId(Connection conn, long resourceId, String sql) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, resourceId);
			try (ResultSet resultSet = statement.executeQuery()) {
				return resultSet.next();
			}
		}
	}

	public int disableResource(Connection conn, long resourceId, long unitId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(DISABLE_RESOURCE_SQL)) {
			statement.setLong(1, resourceId);
			statement.setLong(2, unitId);
			return statement.executeUpdate();
		}
	}

	private Optional<DResourceDTO> findResource(Connection conn, long resourceId, String sql) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, resourceId);

			try (ResultSet resultSet = statement.executeQuery()) {
				if (!resultSet.next()) {
					return Optional.empty();
				}
				return Optional.of(mapResourceDTO(resultSet));
			}
		}
	}

}
