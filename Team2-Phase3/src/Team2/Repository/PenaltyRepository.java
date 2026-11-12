package Team2.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DUnitDTO;
import Team2.Global.DatabasePool;

public class PenaltyRepository extends RepositoryBase {

	public PenaltyRepository() {
		// TODO Auto-generated constructor stub
	}

	DPenaltyDTO mapPenaltyDTO(ResultSet rs) throws SQLException {

		try {

			Timestamp processedAtTS = rs.getTimestamp("Processed_at");
			// P.Penalty_Id, P.Point_delta, P.Reason, P.Processed_at,
			// P.Penalized_membership_id, P.Processor_membership_id, Loan_id

			LocalDateTime processedAt = processedAtTS == null ? null : processedAtTS.toLocalDateTime();

			Integer loanId = rs.getInt("Loan_id");
			if (rs.wasNull())
				loanId = null;

			return new DPenaltyDTO(rs.getLong("Penalty_Id"), rs.getLong("Point_delta"), rs.getString("Reason"),
					processedAt, rs.getLong("Penalized_membership_id"), rs.getLong("Processor_membership_id"), loanId);
		} catch (Exception ea) {
			throw new SQLException("내부 처리 오류입니다.");
		}
	}

	/***
	 * 특정 유닛의 특정 멤버십에 대해 벌점 부여
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public int addPenalty(Connection conn, long pointDelta, String reason, long penalizedMembershipId,
			long ProcessorMembershipId, Long loanId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"INSERT INTO PENALTY (Point_delta, Reason, Penalized_membership_id, Processor_membership_id, Loan_id) VALUES(?,?,?,?,?)",
				new String[] { "Penalty_id" })) {
//		st.setString(1, unitName);

			st.setLong(1, pointDelta);
			st.setString(2, reason);
			st.setLong(3, penalizedMembershipId);
			st.setLong(4, ProcessorMembershipId);
			if (loanId == null)
				st.setNull(5, Types.NUMERIC);
			else
				st.setLong(5, loanId);

			st.executeUpdate();

			try (ResultSet rs = st.getGeneratedKeys()) {
				if (rs.next())
					return rs.getInt(1);

			}
		}
		throw new SQLException("새 리소스 생성 쿼리에 실패했습니다.");
	}

	/***
	 * 특정 유닛의 특정 사용자에 대해서 페널티 기록 조회
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public List<DPenaltyDTO> listPenalty(Connection conn, long membershipId) throws SQLException {

		List<DPenaltyDTO> penalties = new LinkedList<DPenaltyDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT P.Penalty_Id, P.Point_delta, P.Reason, P.Processed_at, P.Penalized_membership_id, P.Processor_membership_id, Loan_id FROM PENALTY P WHERE P.Penalized_membership_id = ?")) {
			st.setLong(1, membershipId);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					penalties.add(mapPenaltyDTO(rs));
				}
			}
		}

		return penalties;
	}

	/***
	 * 특정 유닛에 대한 모든 페널티 기록을 조회
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public List<DPenaltyDTO> listPenaltyByManagementUnitId(Connection conn, long unitId) throws SQLException {

		List<DPenaltyDTO> penalties = new LinkedList<DPenaltyDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT P.Penalty_Id, P.Point_delta, P.Reason, P.Processed_at, P.Penalized_membership_id, P.Processor_membership_id, P.Loan_id FROM PENALTY P, MEMBERSHIP M WHERE M.Management_unit_id = ? AND M.Membership_id = P.Penalized_membership_id")) {
			st.setLong(1, unitId);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					penalties.add(mapPenaltyDTO(rs));
				}
			}
		}

		return penalties;
	}

}
