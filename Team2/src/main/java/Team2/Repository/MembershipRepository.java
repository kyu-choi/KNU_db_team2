package Team2.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.Global.DatabasePool;

public class MembershipRepository extends RepositoryBase {

	public MembershipRepository() {
		super();
		// TODO Auto-generated constructor stub
	}

	private static final String MEMBERSHIP_COLUMNS = "Membership_id, Joined_at, Member_role, Member_status, "
			+ "User_id, Management_unit_id ";

	private static final String FIND_BY_USER_AND_UNIT_SQL = "SELECT " + MEMBERSHIP_COLUMNS + "FROM MEMBERSHIP "
			+ "WHERE User_id = ? AND Management_unit_id = ?";

	private static final String FIND_ACTIVE_BY_USER_AND_UNIT_FOR_UPDATE_SQL =
			"SELECT M.Membership_id, M.Joined_at, M.Member_role, M.Member_status, "
			+ "M.User_id, M.Management_unit_id FROM MEMBERSHIP M "
			+ "JOIN KNU_USER U ON U.User_id = M.User_id "
			+ "JOIN MANAGEMENT_UNIT MU ON MU.Unit_id = M.Management_unit_id "
			+ "WHERE M.User_id = ? AND M.Management_unit_id = ? "
			+ "AND M.Member_status = 'ACTIVE' AND U.User_status = 'ACTIVE' "
			+ "AND MU.Unit_status = 'ACTIVE' FOR UPDATE OF M.Member_status";

	private static final String FIND_BY_ID_SQL = "SELECT " + MEMBERSHIP_COLUMNS
			+ "FROM MEMBERSHIP WHERE Membership_id = ?";

	private static final String FIND_ACTIVE_BY_ID_SQL = "SELECT M.Membership_id, M.Joined_at, M.Member_role, M.Member_status, "
			+ "M.User_id, M.Management_unit_id " + "FROM MEMBERSHIP M " + "JOIN KNU_USER U ON U.User_id = M.User_id "
			+ "JOIN MANAGEMENT_UNIT MU ON MU.Unit_id = M.Management_unit_id " + "WHERE M.Membership_id = ? "
			+ "AND M.Member_status = 'ACTIVE' " + "AND U.User_status = 'ACTIVE' " + "AND MU.Unit_status = 'ACTIVE'";

	private static final String LOCK_ACTIVE_BY_ID_SQL = FIND_ACTIVE_BY_ID_SQL + " FOR UPDATE OF M.Member_status";

	private static final String INSERT_MEMBERSHIP_SQL = "INSERT INTO MEMBERSHIP "
			+ "(Member_role, Member_status, User_id, Management_unit_id) " + "VALUES (?, 'ACTIVE', ?, ?)";

	private static final String REACTIVATE_MEMBERSHIP_SQL = "UPDATE MEMBERSHIP "
			+ "SET Member_status = 'ACTIVE', Member_role = 'MEMBER' " + "WHERE Membership_id = ? "
			+ "AND Member_status = 'WITHDRAWN'";

	private static final String WITHDRAW_MEMBERSHIP_SQL = "UPDATE MEMBERSHIP "
			+ "SET Member_status = 'WITHDRAWN' WHERE Membership_id = ? AND Member_status = 'ACTIVE'";

	private static final String LIST_ACTIVE_BY_UNIT_SQL =
			"SELECT M.Membership_id, M.Joined_at, M.Member_role, M.Member_status, "
			+ "M.User_id, M.Management_unit_id FROM MEMBERSHIP M "
			+ "JOIN KNU_USER U ON U.User_id = M.User_id "
			+ "JOIN MANAGEMENT_UNIT MU ON MU.Unit_id = M.Management_unit_id "
			+ "WHERE M.Management_unit_id = ? AND M.Member_status = 'ACTIVE' "
			+ "AND U.User_status = 'ACTIVE' AND MU.Unit_status = 'ACTIVE' "
			+ "ORDER BY M.Membership_id";

	private static final String LOCK_ACTIVE_ADMINS_BY_UNIT_SQL =
			"SELECT M.Membership_id, M.Joined_at, M.Member_role, M.Member_status, "
			+ "M.User_id, M.Management_unit_id FROM MEMBERSHIP M "
			+ "JOIN KNU_USER U ON U.User_id = M.User_id "
			+ "JOIN MANAGEMENT_UNIT MU ON MU.Unit_id = M.Management_unit_id "
			+ "WHERE M.Management_unit_id = ? AND M.Member_status = 'ACTIVE' "
			+ "AND M.Member_role = 'ADMIN' AND U.User_status = 'ACTIVE' "
			+ "AND MU.Unit_status = 'ACTIVE' ORDER BY M.Membership_id "
			+ "FOR UPDATE OF M.Member_status";

	private static final String EXISTS_ACTIVE_ACCESS_SQL = "SELECT 1 " + "FROM MEMBERSHIP M "
			+ "JOIN KNU_USER U ON U.User_id = M.User_id " + "JOIN MANAGEMENT_UNIT MU "
			+ "ON MU.Unit_id = M.Management_unit_id " + "WHERE M.User_id = ? " + "AND M.Management_unit_id = ? "
			+ "AND M.Member_status = 'ACTIVE' " + "AND U.User_status = 'ACTIVE' " + "AND MU.Unit_status = 'ACTIVE'";

	/**
	 * 사용자, 관리 유닛, 멤버십이 모두 ACTIVE인지 확인한다.
	 *
	 * <p>
	 * 메서드 이름은 기존 호출 코드와의 호환성을 위해 유지한다.
	 * </p>
	 */
	public boolean existsActiveMembership(Connection conn, long userId, long unitId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(EXISTS_ACTIVE_ACCESS_SQL)) {
			statement.setLong(1, userId);
			statement.setLong(2, unitId);

			try (ResultSet resultSet = statement.executeQuery()) {
				return resultSet.next();
			}
		}
	}

	/**
	 * 상태와 관계없이 사용자와 유닛 조합의 기존 멤버십을 조회한다.
	 */
	public Optional<DMembershipDTO> findByUserAndUnit(Connection conn, long userId, long unitId) throws SQLException {
		return findByUserAndUnit(conn, userId, unitId, FIND_BY_USER_AND_UNIT_SQL);
	}

	/**
	 * 사용자와 Unit이 모두 ACTIVE인 멤버십 행을 상태 변경 전에 잠근다.
	 */
	public Optional<DMembershipDTO> findActiveByUserAndUnitForUpdate(
			Connection conn, long userId, long unitId) throws SQLException {
		return findByUserAndUnit(conn, userId, unitId, FIND_ACTIVE_BY_USER_AND_UNIT_FOR_UPDATE_SQL);
	}

	private Optional<DMembershipDTO> findByUserAndUnit(
			Connection conn, long userId, long unitId, String sql) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, userId);
			statement.setLong(2, unitId);

			try (ResultSet resultSet = statement.executeQuery()) {
				if (!resultSet.next()) {
					return Optional.empty();
				}
				return Optional.of(mapMembershipDTO(resultSet));
			}
		}
	}

	/**
	 * 상태와 관계없이 Membership_id로 멤버십을 조회한다.
	 */
	public Optional<DMembershipDTO> findById(Connection conn, long membershipId) throws SQLException {
		return findById(conn, membershipId, FIND_BY_ID_SQL);
	}

	/**
	 * 멤버십, 사용자, 관리 유닛이 모두 ACTIVE인 멤버십을 ID로 조회한다.
	 */
	public Optional<DMembershipDTO> findActiveMembershipById(Connection conn, long membershipId) throws SQLException {
		return findById(conn, membershipId, FIND_ACTIVE_BY_ID_SQL);
	}

	/**
	 * 활성 멤버십을 조회하면서 해당 MEMBERSHIP 행을 잠근다.
	 */
	public Optional<DMembershipDTO> findActiveMembershipByIdForUpdate(Connection conn, long membershipId)
			throws SQLException {
		return findById(conn, membershipId, LOCK_ACTIVE_BY_ID_SQL);
	}

	/**
	 * 일반 사용자의 신규 MEMBER 멤버십을 만들고 생성된 ID를 반환한다.
	 */
	public long insertMembership(Connection conn, long userId, long unitId, String memberType) throws SQLException {
		String[] generatedColumns = { "MEMBERSHIP_ID" };

		try (PreparedStatement statement = conn.prepareStatement(INSERT_MEMBERSHIP_SQL, generatedColumns)) {
			statement.setString(1, memberType);
			statement.setLong(2, userId);
			statement.setLong(3, unitId);

			int affectedRows = statement.executeUpdate();
			if (affectedRows != 1) {
				throw new SQLException("멤버십 생성에 실패했습니다. 변경된 행 수: " + affectedRows);
			}

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (!generatedKeys.next()) {
					throw new SQLException("생성된 Membership_id를 가져오지 못했습니다.");
				}
				return generatedKeys.getLong(1);
			}
		}
	}
	public long insertMembership(Connection conn, long userId, long unitId) throws SQLException {
		
		return insertMembership(conn, userId, unitId, "MEMBER");
	}

	/**
	 * WITHDRAWN 멤버십을 일반 MEMBER로 재활성화한다. Membership_id와 최초 Joined_at은 유지하며, 과거 ADMIN
	 * 권한은 복구하지 않는다.
	 */
	public int reactivateMembership(Connection conn, long membershipId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(REACTIVATE_MEMBERSHIP_SQL)) {
			statement.setLong(1, membershipId);
			return statement.executeUpdate();
		}
	}

	/**
	 * ACTIVE 멤버십을 삭제하지 않고 WITHDRAWN 상태로 변경한다.
	 */
	public int withdrawMembership(Connection conn, long membershipId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(WITHDRAW_MEMBERSHIP_SQL)) {
			statement.setLong(1, membershipId);
			return statement.executeUpdate();
		}
	}

	/**
	 * Unit의 ACTIVE 멤버십만 조회한다.
	 */
	public List<DMembershipDTO> listActiveMembershipsByUnitId(Connection conn, long unitId) throws SQLException {
		List<DMembershipDTO> memberships = new LinkedList<>();
		try (PreparedStatement statement = conn.prepareStatement(LIST_ACTIVE_BY_UNIT_SQL)) {
			statement.setLong(1, unitId);
			try (ResultSet resultSet = statement.executeQuery()) {
				while (resultSet.next()) {
					memberships.add(mapMembershipDTO(resultSet));
				}
			}
		}
		return memberships;
	}

	/**
	 * 마지막 ADMIN 검사와 상태 변경을 직렬화하기 위해 ACTIVE ADMIN 행 전체를 잠근다.
	 */
	public List<DMembershipDTO> lockActiveAdminsByUnitId(Connection conn, long unitId) throws SQLException {
		List<DMembershipDTO> admins = new LinkedList<>();
		try (PreparedStatement statement = conn.prepareStatement(LOCK_ACTIVE_ADMINS_BY_UNIT_SQL)) {
			statement.setLong(1, unitId);
			try (ResultSet resultSet = statement.executeQuery()) {
				while (resultSet.next()) {
					admins.add(mapMembershipDTO(resultSet));
				}
			}
		}
		return admins;
	}

	private Optional<DMembershipDTO> findById(Connection conn, long membershipId, String sql) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, membershipId);

			try (ResultSet resultSet = statement.executeQuery()) {
				if (!resultSet.next()) {
					return Optional.empty();
				}
				return Optional.of(mapMembershipDTO(resultSet));
			}
		}
	}

	private DMembershipDTO mapMembershipDTO(ResultSet resultSet) throws SQLException {
		Timestamp joinedTimestamp = resultSet.getTimestamp("Joined_at");
		LocalDateTime joinedAt = joinedTimestamp == null ? null : joinedTimestamp.toLocalDateTime();

		return new DMembershipDTO(resultSet.getLong("Membership_id"), joinedAt, resultSet.getString("Member_role"),
				resultSet.getString("Member_status"), resultSet.getLong("User_id"),
				resultSet.getLong("Management_unit_id"));
	}

	//////////////////////////////////////////////////////////////////////////

	public List<DMembershipDTO> listMembershipsByUserId(Connection conn, long userId) throws SQLException {

		List<DMembershipDTO> penalties = new LinkedList<DMembershipDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"""
						SELECT Membership_id, Joined_at, Member_role, Member_status, User_id, Management_unit_id FROM MEMBERSHIP WHERE User_id = ?
						ORDER BY Joined_at DESC
						""")) {
			st.setLong(1, userId);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					penalties.add(mapMembershipDTO(rs));
				}
				return penalties;
			}
		}
	}

	public List<DMembershipDTO> listMembershipsByUnitId(Connection conn, long unitId) throws SQLException {

		List<DMembershipDTO> penalties = new LinkedList<DMembershipDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"""
						SELECT Membership_id, Joined_at, Member_role, Member_status, User_id, Management_unit_id FROM MEMBERSHIP WHERE Management_unit_id = ?
						ORDER BY Joined_at DESC
						""")) {
			st.setLong(1, unitId);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					penalties.add(mapMembershipDTO(rs));
				}

				return penalties;
			}
		}
	}

	public Optional<DMembershipDTO> getMembership(Connection conn, long membershipId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"""
						SELECT Membership_id, Joined_at, Member_role, Member_status, User_id, Management_unit_id FROM MEMBERSHIP WHERE Membership_id = ?
						""")) {
			st.setLong(1, membershipId);

			try (ResultSet rs = st.executeQuery()) {

				if (rs.next()) {
					return Optional.of(mapMembershipDTO(rs));
				}

				return Optional.empty();
			}
		}
	}

	public Optional<DMembershipDTO> getMembershipByUserIdAndUnitId(Connection conn, long userId, long unitId)
			throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"""
						SELECT Membership_id, Joined_at, Member_role, Member_status, User_id, Management_unit_id FROM MEMBERSHIP WHERE User_id = ? AND Management_unit_id = ?
						""")) {
			st.setLong(1, userId);
			st.setLong(2, unitId);

			try (ResultSet rs = st.executeQuery()) {

				if (rs.next()) {
					return Optional.of(mapMembershipDTO(rs));
				}
				;

				return Optional.empty();
			}
		}
	}

	public boolean isUser(Connection conn, long membershipId1, long managementUnitId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"""
						SELECT COUNT(*) FROM MEMBERSHIP WHERE Membership_id = ? AND Management_unit_id = ? AND Member_status = 'ACTIVE'
						""")) {
			st.setLong(1, membershipId1);
			st.setLong(2, managementUnitId);

			try (ResultSet rs = st.executeQuery()) {

				if (rs.next()) {
					if (rs.getInt(1) > 0)
						return true;

				}

				return false;
			}
		}
	}

	public boolean isUserByUserId(Connection conn, long userId, long managementUnitId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement("""
				SELECT COUNT(*) FROM MEMBERSHIP WHERE User_id = ? AND Management_unit_id = ?
				""")) {
			st.setLong(1, userId);
			st.setLong(2, managementUnitId);

			try (ResultSet rs = st.executeQuery()) {

				if (rs.next()) {
					if (rs.getInt(1) > 0)
						return true;

				}

				return false;
			}

		}
	}

	public boolean isAdmin(Connection conn, long membershipId1, long managementUnitId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"""
						SELECT COUNT(*) FROM MEMBERSHIP WHERE Membership_id = ? AND Management_unit_id = ? AND Member_status = 'ACTIVE' AND Member_role = 'ADMIN'
						""")) {
			st.setLong(1, membershipId1);
			st.setLong(2, managementUnitId);

			try (ResultSet rs = st.executeQuery()) {

				if (rs.next()) {
					if (rs.getInt(1) > 0)
						return true;
				}
				return false;
			}
		}
	}

	public boolean isAdminByUserId(Connection conn, long userId, long managementUnitId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"""
						SELECT COUNT(*) FROM MEMBERSHIP WHERE User_id = ? AND Management_unit_id = ? AND Member_status = 'ACTIVE' AND Member_role = 'ADMIN'
						""")) {
			st.setLong(1, userId);
			st.setLong(2, managementUnitId);

			try (ResultSet rs = st.executeQuery()) {

				if (rs.next()) {
					if (rs.getInt(1) > 0)
						return true;
				}
			}

		}
		return false;
	}

	public boolean isSameUnit(Connection conn, long membershipId1, long membershipId2) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"""
						SELECT COUNT(*) FROM MEMBERSHIP M1 JOIN MEMBERSHIP M2 ON M1.Management_unit_id = M2.Management_unit_id WHERE M1.Membership_id = ? AND M2.Membership_id = ?
						""")) {
			st.setLong(1, membershipId1);
			st.setLong(2, membershipId2);

			try (ResultSet rs = st.executeQuery()) {

				if (rs.next()) {
					if (rs.getInt(1) > 0)
						return true;
				}
			}

			return false;
		}
	}

}
