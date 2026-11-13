package Team2.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import Team2.DTO.DUserDTO;

/**
 * KNU_USER 테이블에 접근하는 Repository이다.
 * 전달받은 Connection의 종료, commit, rollback은 호출자가 담당한다.
 */
public class UserRepository {
    private static final String INSERT_USER_SQL =
            "INSERT INTO KNU_USER (Name) VALUES (?)";

    private static final String FIND_USER_BY_ID_SQL =
            "SELECT User_id, Name, User_status "
                    + "FROM KNU_USER "
                    + "WHERE User_id = ?";

    /**
     * 사용자를 등록하고 DB가 생성한 User_id를 반환한다.
     */
    public long insertUser(Connection conn, String name) throws SQLException {
        // Oracle JDBC에서 자동 생성 키를 받을 컬럼을 명시한다.
        String[] generatedColumns = {"USER_ID"};

        try (PreparedStatement statement =
                     conn.prepareStatement(INSERT_USER_SQL, generatedColumns)) {
            statement.setString(1, name);

            int affectedRows = statement.executeUpdate();
            if (affectedRows != 1) {
                throw new SQLException(
                        "사용자 등록에 실패했습니다. 변경된 행 수: " + affectedRows);
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("등록된 사용자의 User_id를 가져오지 못했습니다.");
                }
                return generatedKeys.getLong(1);
            }
        }
    }

    /**
     * User_id에 해당하는 사용자를 조회한다.
     */
    public Optional<DUserDTO> findUserById(Connection conn, long userId)
            throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(FIND_USER_BY_ID_SQL)) {
            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                DUserDTO user = new DUserDTO(
                        resultSet.getLong("User_id"),
                        resultSet.getString("Name"),
                        resultSet.getString("User_status"));
                return Optional.of(user);
            }
        }
    }
}
