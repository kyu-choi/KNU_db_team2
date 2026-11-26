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

import Team2.DTO.DNoticeDTO;
import Team2.Global.DatabasePool;

public class NoticeRepository extends RepositoryBase {

	private DNoticeDTO mapNoticeDTO(ResultSet resultSet) throws SQLException {
		Timestamp createdTimestamp = resultSet.getTimestamp("Created_at");
		Timestamp updatedTimestamp = resultSet.getTimestamp("Updated_at");

		LocalDateTime createdAt = createdTimestamp == null ? null : createdTimestamp.toLocalDateTime();
		LocalDateTime updatedAt = updatedTimestamp == null ? null : updatedTimestamp.toLocalDateTime();

		return new DNoticeDTO(resultSet.getLong("Notice_id"), resultSet.getString("Title"),
				// Oracle JDBC는 CLOB 컬럼을 getString으로 변환해 읽을 수 있다.
				resultSet.getString("Content"), createdAt, updatedAt, resultSet.getLong("Membership_id"),
				resultSet.getLong("Management_unit_id"));
	}

	public NoticeRepository() {

		// TODO Auto-generated constructor stub
	}

	/***
	 * 특정 유닛에 대해 공지 사항 작성
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public long addNotice(Connection conn, String title, String content, long membershipId, long managementUnitId)
			throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"INSERT INTO NOTICE (Title, Content, Membership_id, Management_unit_id) VALUES (?,?,?,?)",
				new String[] { "Notice_id" })) {
//		st.setString(1, unitName);

			st.setString(1, title);
			st.setString(2, content);
			st.setLong(3, membershipId);
			st.setLong(4, managementUnitId);

			st.executeUpdate();

			try (ResultSet rs = st.getGeneratedKeys()) {
				if (rs.next())
					return rs.getLong(1);
			}
		}

		throw new SQLException("새 리소스 생성 쿼리에 실패했습니다.");
	}

	/***
	 * 특정 유닛에 대해 공지 사항 작성
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public int delNotice(Connection conn, long noticeId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement("DELETE FROM NOTICE WHERE Notice_id = ?")) {
//		st.setString(1, unitName);

			st.setLong(1, noticeId);

			return st.executeUpdate();

		}
	}

	public Optional<DNoticeDTO> getNotice(Connection conn, long noticeId) throws SQLException {

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT Notice_id, Title, Content, Created_at, Updated_at, Membership_id, Management_unit_id FROM NOTICE WHERE Notice_id = ?")) {
			st.setLong(1, noticeId);

			try (ResultSet rs = st.executeQuery()) {
				if (rs.next()) {

					return Optional.of(mapNoticeDTO(rs));
				} else {
					return Optional.empty();
				}
			}
		}

	}

	public boolean exist(Connection conn, long noticeId) throws SQLException {
		return getNotice(conn, noticeId).isEmpty() ? false : true;
	}

	/***
	 * 특정 유닛에 대해 작성된 공지 조회
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public List<DNoticeDTO> listNotice(Connection conn, long managementUnitId) throws SQLException {

		List<DNoticeDTO> notices = new LinkedList<DNoticeDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT Notice_id, Title, Content, Created_at, Updated_at, Membership_id, Management_unit_id FROM NOTICE WHERE Management_unit_id = ?")) {
			st.setLong(1, managementUnitId);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					notices.add(mapNoticeDTO(rs));
				}
			}
		}
		return notices;
	}

}
