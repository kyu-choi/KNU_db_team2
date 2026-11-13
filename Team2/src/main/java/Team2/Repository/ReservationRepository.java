package Team2.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import Team2.DTO.DReservationDTO;

/**
 * RESERVATION 테이블의 조회, 등록, 취소를 담당한다.
 */
public class ReservationRepository {
	private static final String FIND_RESERVATION_BY_ID_SQL = "SELECT Reservation_id, Requested_at, Start_at, End_at, "
			+ "Reservation_status, Membership_id, Resource_id " + "FROM RESERVATION WHERE Reservation_id = ?";

	private static final String LOCK_RESERVATION_BY_ID_SQL = FIND_RESERVATION_BY_ID_SQL + " FOR UPDATE";

	private static final String EXISTS_OVERLAPPING_RESERVATION_SQL = "SELECT 1 FROM RESERVATION "
			+ "WHERE Resource_id = ? " + "AND Reservation_status = 'CONFIRMED' " + "AND Start_at < ? "
			+ "AND End_at > ?";

	private static final String INSERT_RESERVATION_SQL = "INSERT INTO RESERVATION "
			+ "(Start_at, End_at, Reservation_status, Membership_id, Resource_id) "
			+ "VALUES (?, ?, 'CONFIRMED', ?, ?)";

	private static final String CANCEL_RESERVATION_SQL = "UPDATE RESERVATION SET Reservation_status = 'CANCELLED' "
			+ "WHERE Reservation_id = ? " + "AND Reservation_status = 'CONFIRMED'";

	public Optional<DReservationDTO> findReservationById(Connection conn, long reservationId) throws SQLException {
		return findReservation(conn, reservationId, FIND_RESERVATION_BY_ID_SQL);
	}

	public Optional<DReservationDTO> findReservationByIdForUpdate(Connection conn, long reservationId)
			throws SQLException {
		return findReservation(conn, reservationId, LOCK_RESERVATION_BY_ID_SQL);
	}

	public boolean existsOverlappingReservation(Connection conn, long resourceId, LocalDateTime startAt,
			LocalDateTime endAt) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(EXISTS_OVERLAPPING_RESERVATION_SQL)) {
			statement.setLong(1, resourceId);
			statement.setTimestamp(2, Timestamp.valueOf(endAt));
			statement.setTimestamp(3, Timestamp.valueOf(startAt));

			try (ResultSet resultSet = statement.executeQuery()) {
				return resultSet.next();
			}
		}
	}

	public long insertReservation(Connection conn, long membershipId, long resourceId, LocalDateTime startAt,
			LocalDateTime endAt) throws SQLException {
		String[] generatedColumns = { "RESERVATION_ID" };

		try (PreparedStatement statement = conn.prepareStatement(INSERT_RESERVATION_SQL, generatedColumns)) {
			statement.setTimestamp(1, Timestamp.valueOf(startAt));
			statement.setTimestamp(2, Timestamp.valueOf(endAt));
			statement.setLong(3, membershipId);
			statement.setLong(4, resourceId);

			int affectedRows = statement.executeUpdate();
			if (affectedRows != 1) {
				throw new SQLException("예약 생성에 실패했습니다. 변경된 행 수: " + affectedRows);
			}

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (!generatedKeys.next()) {
					throw new SQLException("생성된 Reservation_id를 가져오지 못했습니다.");
				}
				return generatedKeys.getLong(1);
			}
		}
	}

	public int cancelReservation(Connection conn, long reservationId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(CANCEL_RESERVATION_SQL)) {
			statement.setLong(1, reservationId);
			return statement.executeUpdate();
		}
	}

	private Optional<DReservationDTO> findReservation(Connection conn, long reservationId, String sql)
			throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, reservationId);

			try (ResultSet resultSet = statement.executeQuery()) {
				if (!resultSet.next()) {
					return Optional.empty();
				}
				return Optional.of(mapReservation(resultSet));
			}
		}
	}

	public List<DReservationDTO> listReservationByResourceId(Connection conn, long resourceId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(
				"SELECT Reservation_id, Requested_at, Start_at, End_at, Reservation_status, Membership_id, Resource_id FROM RESERVATION WHERE Resource_id = ?")) {
			statement.setLong(1, resourceId);

			try (ResultSet rs = statement.executeQuery()) {

				List<DReservationDTO> result = new ArrayList<DReservationDTO>();
				while (rs.next()) {
					result.add(mapReservation(rs));
				}

				return result;
			}
		}
	}
	public List<DReservationDTO> listReservationByMembership_id(Connection conn, long membershipId) throws SQLException {
		try (PreparedStatement statement = conn.prepareStatement(
				"SELECT Reservation_id, Requested_at, Start_at, End_at, Reservation_status, Membership_id, Resource_id FROM RESERVATION WHERE Membership_id = ?")) {
			statement.setLong(1, membershipId);

			try (ResultSet rs = statement.executeQuery()) {

				List<DReservationDTO> result = new ArrayList<DReservationDTO>();
				while (rs.next()) {
					result.add(mapReservation(rs));
				}

				return result;
			}
		}
	}

	private DReservationDTO mapReservation(ResultSet resultSet) throws SQLException {
		return new DReservationDTO(resultSet.getLong("Reservation_id"),
				toLocalDateTime(resultSet.getTimestamp("Requested_at")),
				toLocalDateTime(resultSet.getTimestamp("Start_at")), toLocalDateTime(resultSet.getTimestamp("End_at")),
				resultSet.getString("Reservation_status"), resultSet.getLong("Membership_id"),
				resultSet.getLong("Resource_id"));
	}

	private LocalDateTime toLocalDateTime(Timestamp timestamp) {
		return timestamp == null ? null : timestamp.toLocalDateTime();
	}
}
