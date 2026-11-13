package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import Team2.DTO.DUnitDTO;
import Team2.DTO.DUserDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.UserRepository;

/**
 * 사용자 입력 검증과 회원가입 흐름을 담당하는 Service이다.
 */
public class UserService extends ServiceBase {
	private static final int MAX_NAME_LENGTH = 100;

	private final UserRepository userRepository;

	public UserService(DatabasePool dbPool, UserRepository userRepository) {
		super(dbPool);

		this.userRepository = Objects.requireNonNull(userRepository, "userRepository는 null일 수 없습니다.");
	}

	/**
	 * 이름의 앞뒤 공백을 제거하고 저장 가능한 이름인지 검사한다.
	 *
	 * @return 검증과 공백 정리가 끝난 이름
	 */
	public String validateUserName(String name) {
		if (name == null) {
			throw new IllegalArgumentException("이름은 null일 수 없습니다.");
		}

		String trimmedName = name.trim();
		if (trimmedName.isEmpty()) {
			throw new IllegalArgumentException("이름은 비어 있을 수 없습니다.");
		}

		// 보조 문자를 포함한 유니코드 문자열도 문자 단위로 센다.
		int characterCount = trimmedName.codePointCount(0, trimmedName.length());
		if (characterCount > MAX_NAME_LENGTH) {
			throw new IllegalArgumentException("이름은 " + MAX_NAME_LENGTH + "자 이하여야 합니다.");
		}

		return trimmedName;
	}

	/**
	 * 이름을 검증한 뒤 사용자를 등록하고 생성된 User_id를 반환한다.
	 */
	private long registerUser(Connection conn, String name) throws SQLException {
		Objects.requireNonNull(conn, "conn은 null일 수 없습니다.");
		String validatedName = validateUserName(name);
		return userRepository.insertUser(conn, validatedName);
	}

	public long registerUser(String name) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			long result= registerUser(conn, name);

			this.commit(conn);
			return result;
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
	}
	
	
	private Optional<DUserDTO> findLoginUser(Connection conn, long id) throws SQLException {
		Optional<DUserDTO> user = userRepository.findUserById(conn, id);
		if (user.isPresent() && !"ACTIVE".equals(user.get().getUserStatus())) {
			throw new IllegalStateException("현재 로그인할 수 없는 상태의 계정입니다.");
		}
		return user;
	}

	/**
	 * User_id로 로그인 가능한 ACTIVE 사용자를 조회한다.
	 * 존재하지 않는 사용자는 Optional.empty(), 로그인 불가 상태는
	 * IllegalStateException으로 구분한다.
	 */
	public Optional<DUserDTO> findLoginUser(long id) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			return findLoginUser(conn, id);
		} finally {
			this.freeConnection(conn);
		}
	}

	public boolean loginUser(long id) throws Exception {
		return findLoginUser(id).isPresent();
	}
}
