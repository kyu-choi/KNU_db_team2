package Team2.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DLoanDTO;
import Team2.DTO.DReservationDTO;

/**
 * LOAN 테이블의 조회, 생성, 반납 처리를 담당한다.
 * 대여 생성 기능은 취소와의 경쟁을 막기 위해 ReservationRepository의
 * findReservationByIdForUpdate()로 같은 예약 행을 먼저 잠가야 한다.
 */
public class LoanRepository {
    private static final String LOAN_COLUMNS =
            "Loan_id, Usage_started_at, Due_at, Returned_at, "
                    + "Return_status, Return_description, Reservation_id ";

    private static final String EXISTS_LOAN_BY_RESERVATION_SQL =
            "SELECT 1 FROM LOAN WHERE Reservation_id = ?";

    private static final String FIND_LOAN_BY_ID_SQL =
            "SELECT " + LOAN_COLUMNS + "FROM LOAN WHERE Loan_id = ?";

    private static final String LOCK_LOAN_BY_ID_SQL =
            FIND_LOAN_BY_ID_SQL + " FOR UPDATE";

    private static final String FIND_LOAN_BY_RESERVATION_ID_SQL =
            "SELECT " + LOAN_COLUMNS + "FROM LOAN WHERE Reservation_id = ?";


    
    private static final String INSERT_LOAN_SQL =
            "INSERT INTO LOAN "
                    + "(Usage_started_at, Due_at, Return_status, Reservation_id) "
                    + "VALUES (?, ?, 'NOT_RETURNED', ?)";

    private static final String UPDATE_RETURN_SQL =
            "UPDATE LOAN "
                    + "SET Returned_at = ?, Return_status = 'RETURNED', "
                    + "Return_description = ? "
                    + "WHERE Loan_id = ? "
                    + "AND Return_status = 'NOT_RETURNED' "
                    + "AND Returned_at IS NULL";

    private static final String DATABASE_CURRENT_TIME_SQL =
            "SELECT CAST(SYSTIMESTAMP AT TIME ZONE 'Asia/Seoul' AS TIMESTAMP) "
                    + "AS Db_now FROM DUAL";

    public boolean existsLoanByReservation(Connection conn, long reservationId)
            throws SQLException {
        try (PreparedStatement statement =
                     conn.prepareStatement(EXISTS_LOAN_BY_RESERVATION_SQL)) {
            statement.setLong(1, reservationId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public Optional<DLoanDTO> findLoanById(Connection conn, long loanId)
            throws SQLException {
        return findLoan(conn, loanId, FIND_LOAN_BY_ID_SQL);
    }

    public Optional<DLoanDTO> findLoanByIdForUpdate(Connection conn, long loanId)
            throws SQLException {
        return findLoan(conn, loanId, LOCK_LOAN_BY_ID_SQL);
    }

    public Optional<DLoanDTO> findLoanByReservationId(
            Connection conn, long reservationId) throws SQLException {
        return findLoan(conn, reservationId, FIND_LOAN_BY_RESERVATION_ID_SQL);
    }

    public long insertLoan(
            Connection conn,
            long reservationId,
            LocalDateTime usageStartedAt,
            LocalDateTime dueAt) throws SQLException {
        String[] generatedColumns = {"LOAN_ID"};

        try (PreparedStatement statement =
                     conn.prepareStatement(INSERT_LOAN_SQL, generatedColumns)) {
            statement.setTimestamp(1, Timestamp.valueOf(usageStartedAt));
            statement.setTimestamp(2, Timestamp.valueOf(dueAt));
            statement.setLong(3, reservationId);

            int affectedRows = statement.executeUpdate();
            if (affectedRows != 1) {
                throw new SQLException(
                        "대여 생성에 실패했습니다. 변경된 행 수: " + affectedRows);
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("생성된 Loan_id를 가져오지 못했습니다.");
                }
                return generatedKeys.getLong(1);
            }
        }
    }

    public int updateReturn(
            Connection conn,
            long loanId,
            LocalDateTime returnedAt,
            String returnDescription) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(UPDATE_RETURN_SQL)) {
            statement.setTimestamp(1, Timestamp.valueOf(returnedAt));
            statement.setString(2, returnDescription);
            statement.setLong(3, loanId);
            return statement.executeUpdate();
        }
    }

    /**
     * 대여·반납 시각의 기준을 Oracle DB 시간으로 통일한다.
     */
    public LocalDateTime findDatabaseCurrentTime(Connection conn) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(DATABASE_CURRENT_TIME_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                throw new SQLException("Oracle DB의 현재 시각을 조회하지 못했습니다.");
            }
            return resultSet.getTimestamp("Db_now").toLocalDateTime();
        }
    }

    private Optional<DLoanDTO> findLoan(
            Connection conn, long id, String sql) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapLoan(resultSet));
            }
        }
    }

	public List<DLoanDTO> listReservationByMembershipId(Connection conn, long membershipId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(
				"SELECT L.Loan_id, L.Usage_started_at, L.Due_at, L.Returned_at, L.Return_status, L.Return_description, L.Reservation_id FROM LOAN L JOIN RESERVATION R ON L.Reservation_id = R.Reservation_id WHERE R.Membership_id = ?")) {
			statement.setLong(1, membershipId);

			try (ResultSet rs = statement.executeQuery()) {

				List<DLoanDTO> result = new ArrayList<DLoanDTO>();
				while (rs.next()) {
					result.add(mapLoan(rs));
				}

				return result;
			}
		}
	}
    
    
    private DLoanDTO mapLoan(ResultSet resultSet) throws SQLException {
        return new DLoanDTO(
                resultSet.getLong("Loan_id"),
                toLocalDateTime(resultSet.getTimestamp("Usage_started_at")),
                toLocalDateTime(resultSet.getTimestamp("Due_at")),
                toLocalDateTime(resultSet.getTimestamp("Returned_at")),
                resultSet.getString("Return_status"),
                resultSet.getString("Return_description"),
                resultSet.getLong("Reservation_id"));
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
