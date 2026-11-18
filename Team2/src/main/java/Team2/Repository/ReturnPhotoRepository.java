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
import Team2.DTO.DPhotoDTO;
import Team2.DTO.DUnitDTO;
import Team2.Global.DatabasePool;

public class ReturnPhotoRepository extends RepositoryBase {

	public ReturnPhotoRepository() {
		// TODO Auto-generated constructor stub
	}

	DPhotoDTO mapDPhotoDTO(ResultSet rs) throws SQLException {

		try {

			Timestamp processedAtTS = rs.getTimestamp("Created_at");
			// P.Penalty_Id, P.Point_delta, P.Reason, P.Processed_at,
			// P.Penalized_membership_id, P.Processor_membership_id, Loan_id

			LocalDateTime processedAt = processedAtTS == null ? null : processedAtTS.toLocalDateTime();

			return new DPhotoDTO(rs.getLong("Loan_id"), rs.getLong("Photo_no"), rs.getString("Photo_path"),
					processedAt);

		} catch (Exception ea) {
			throw new SQLException("내부 처리 오류입니다.");
		}
	}

	/***
	 * 사진 추가
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public long addPhoto(Connection conn, long loanId, long photoNo, String photoPath) throws SQLException {

		try {
			try (PreparedStatement st = conn.prepareStatement(
					// "INSERT INTO RETURN_PHOTO (Loan_id, Photo_no, Photo_path) VALUES(1, (SELECT
					// NVL(MAX(Photo_no),0) +1 FROM RETURN_PHOTO WHERE Loan_id = ?), ?)",
					"INSERT INTO RETURN_PHOTO (Loan_id, Photo_no, Photo_path) VALUES(?,  ?, ?)")) {
//		st.setString(1, unitName);

				st.setLong(1, loanId);
				st.setLong(2, photoNo);
				st.setString(3, photoPath);

				st.executeUpdate();

				return photoNo;
			}
		} catch (Exception ea) {
			throw new SQLException("새 포토 기록 생성 쿼리에 실패했습니다.");

		}
	}

	/***
	 * 해당 사진 기록 조회
	 * 
	 * @param conn
	 * @return
	 * @throws SQLException
	 */
	public List<DPhotoDTO> listPhotos(Connection conn, long loanId) throws SQLException {

		List<DPhotoDTO> photoDTOS = new LinkedList<DPhotoDTO>();

		try (PreparedStatement st = conn.prepareStatement(
				"SELECT Loan_id, Photo_no, Photo_path, Created_at FROM RETURN_PHOTO WHERE Loan_id = ?")) {
			st.setLong(1, loanId);

			try (ResultSet rs = st.executeQuery()) {

				while (rs.next()) {
					photoDTOS.add(mapDPhotoDTO(rs));
				}
			}
		}

		return photoDTOS;
	}

}
