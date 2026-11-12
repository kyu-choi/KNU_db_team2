package Team2.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

import Team2.DTO.DRestrictionDTO;
import Team2.DTO.DUnitDTO;
import Team2.Global.DatabasePool;

public class RestrictionRepository extends RepositoryBase {

	public RestrictionRepository() {
		// TODO Auto-generated constructor stub
	}

	DRestrictionDTO mapRestrictionDTO(ResultSet rs) throws SQLException {

		// T Restriction_id, Ban_at, Unban_at, Reason, Restricted_membership_id,
		// Grantor_membership_id

		try {

			Timestamp banAtTS = rs.getTimestamp("Ban_at");
			Timestamp unbanAtTS = rs.getTimestamp("Unban_at");

			LocalDateTime bandAt = banAtTS == null ? null : banAtTS.toLocalDateTime();
			LocalDateTime unbanAt = unbanAtTS == null ? null : unbanAtTS.toLocalDateTime();

			return new DRestrictionDTO(rs.getLong("Restriction_id"), bandAt, unbanAt, rs.getString("Reason"),
					rs.getLong("Restricted_membership_id"), rs.getLong("Grantor_membership_id"));
		} catch (Exception ea) {
			throw new SQLException("내부 처리 오류입니다.");
		}
	}

	/***
	 * 특정 유닛의 특정 멤버십에 대해 제한 부여
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public int addRestriction(Connection conn, LocalDateTime unbanAt, String reasons, long restrictedMembershipId,
			long grantorMembershipId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"INSERT INTO RESTRICTION (Unban_at, Reason, Restricted_membership_id, Grantor_membership_id) VALUES (?,?,?,?)",
				new String[] { "Restriction_id" })) {
//		st.setString(1, unitName);

			st.setTimestamp(1, Timestamp.valueOf(unbanAt));
			st.setString(2, reasons);
			st.setLong(3, restrictedMembershipId);
			st.setLong(4, grantorMembershipId);

			st.executeUpdate();

			try (ResultSet rs = st.getGeneratedKeys()) {
				if (rs.next())
					return rs.getInt(1);
			}

			throw new SQLException("새 리소스 생성 쿼리에 실패했습니다.");
		}
	}

	/***
	 * 특정 유닛의 특정 멤버십에 대해 제한 부여
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public int delRestriction(Connection conn, long restrictedMembershipId) throws SQLException {

		PreparedStatement st = conn.prepareStatement("DELETE FROM RESTRICTION WHERE Restricted_membership_id = ?");
//		st.setString(1, unitName);

		st.setLong(1, restrictedMembershipId);

		int rows = st.executeUpdate();

		return rows;
	}

	/***
	 * 특정 유닛의 특정 사용자에 대해서 페널티 기록 조회
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public Optional<DRestrictionDTO> getRestrictionByRestrictedMembershipId(Connection conn,
			long restrictedMembershipId) throws SQLException {

		Optional<DRestrictionDTO> res = Optional.empty();

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT Restriction_id, Ban_at, Unban_at, Reason, Restricted_membership_id, Grantor_membership_id FROM RESTRICTION WHERE Restricted_membership_id = ?")) {
			st.setLong(1, restrictedMembershipId);

			try (ResultSet rs = st.executeQuery()) {

				if (rs.next()) {

					res = Optional.of(mapRestrictionDTO(rs));
				} else {
					res = Optional.empty();
				}

				return res;
			}
		}
	}

	private static final String EXISTS_RESTRICTION_FOR_PERIOD_SQL = "SELECT 1 FROM RESTRICTION "
			+ "WHERE Restricted_membership_id = ? " + "AND Ban_at < ? " + "AND Unban_at > ?";

	public boolean existsRestrictionForPeriod(Connection conn, long membershipId, LocalDateTime startAt,
			LocalDateTime endAt) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(EXISTS_RESTRICTION_FOR_PERIOD_SQL)) {
			statement.setLong(1, membershipId);
			statement.setTimestamp(2, Timestamp.valueOf(endAt));
			statement.setTimestamp(3, Timestamp.valueOf(startAt));

			try (ResultSet resultSet = statement.executeQuery()) {
				return resultSet.next();
			}
		}
	}

}
