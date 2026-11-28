package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DNoticeDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.MembershipRepository;
import Team2.Repository.NoticeRepository;
import Team2.Repository.UnitRepository;

public class NoticeService extends ServiceBase {

	private final UnitRepository unitRepository;
	private final NoticeRepository noticeRepository;
	private final MembershipService membershipService;

	private final MembershipRepository membershipRepository;

	public NoticeService(DatabasePool dbPool, NoticeRepository noticeRepository, UnitRepository unitRepository,
			MembershipService membershipService, MembershipRepository membershipRepository) {
		super(dbPool);
		this.noticeRepository = noticeRepository;
		this.unitRepository = unitRepository;
		this.membershipService = membershipService;
		this.membershipRepository = membershipRepository;
	}

	/***
	 * 새 공지 사항을 등록합니다. 공지 사항을 등록하는 멤버가 해당 유닛의 관리자인지 확인을 진행하고 권한이 있으면 등록 수행후 등록한 게시글
	 * 번호를 반환합니다.
	 * 
	 * @param title
	 * @param content
	 * @param actorUserId
	 * @param managementUnitId
	 * @return
	 * @throws Exception
	 */
	public long addNotice(Connection conn, String title, String content, long actorUserId, long managementUnitId)
			throws Exception {

		try {

			if (title == null || title.isBlank() || content == null || content.isBlank()) {
				throw new IllegalArgumentException("제목과 내용을 입력해 주세요.");
			}
			title = title.trim();
			content = content.trim();
			if (!unitRepository.lockActiveUnitById(conn, managementUnitId)) {
				throw new SecurityException("ACTIVE 상태의 Unit에만 공지사항을 등록할 수 있습니다.");
			}
			if (!isActiveAdmin(conn, actorUserId, managementUnitId)) {
				throw new SecurityException("해당 Unit의 ACTIVE ADMIN만 공지사항을 등록할 수 있습니다.");
			}

			// TODO managementUnitId가 존재하는지 확인
			if (unitRepository.exists(conn, managementUnitId) == false)
				throw new Exception("잘못된 유닛 아이디입니다.");

			Optional<DMembershipDTO> actorMembership = membershipRepository.getMembershipByUserIdAndUnitId(conn,
					actorUserId, managementUnitId);
			if (actorMembership.isEmpty())
				throw new Exception("해당 사용자는 해당 유닛의 이용자가 아닙니다.");

			// TODO membershipId가 managementUnitId에 대해 관리자인지 확인
			if (membershipService.isAdminByUserId(conn, actorUserId, managementUnitId) == false)
				throw new Exception("이 작업을 수행하려면 관리자여야 합니다.");

			long result = noticeRepository.addNotice(conn, title, content, actorMembership.get().getMembershipId(),
					managementUnitId);

			return result;
		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		}

	}

	public long addNotice(String title, String content, long actorUserId, long managementUnitId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			long result = addNotice(conn, title, content, actorUserId, managementUnitId);


			this.commit(conn);
			return result;
			
		}catch(Exception e) {
			if (conn != null) this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	}

	//
	// /**
	// * 특정 관리 유닛에 게시된 공지 사항 게시글들을 확인합니다.
	// * @param managementUnitId
	// * @return
	// * @throws Exception
	// */
	// public List<DNoticeDTO> listNotice(int managementUnitId) throws Exception{
	// Connection conn = null;
	// try {
	// conn = this.getConnection();
	//
	// //TODO managementUnitId가 존재하는지 확인
	// if(unitRepository.exists(conn, managementUnitId)==false)
	// throw new Exception("잘못된 유닛 아이디입니다.");
	//
	// return noticeRepository.listNotice(conn, managementUnitId);
	//
	// } catch (SQLException e) {
	// throw new Exception("Internal Server Error : " + e.getMessage());
	// }finally {
	// this.freeConnection(conn);
	// }
	//
	//
	// }
	//
	//
	// 권한 처리등이 존재하는 '팀원'의 작업 메서드로 교체하여 임시 주석 처리
	//
	//

	/***
	 * 관리 유닛의 공지사항 목록을 조회한다.
	 *
	 * 사용자 계정, 관리 유닛, 멤버십이 모두 ACTIVE인 경우에만 조회한다. authenticatedUserId는 UI의 임의 입력값이
	 * 아니라 로그인 또는 세션에서 확인된 현재 사용자 ID를 전달해야 한다.
	 * 
	 * @param authenticatedUserId
	 * @param unitId
	 * @return
	 * @throws SQLException
	 * @throws InterruptedException
	 */
	public List<DNoticeDTO> listNotice(Connection conn, long authenticatedUserId, long unitId)
			throws SQLException, InterruptedException {

		Objects.requireNonNull(conn, "conn은 null일 수 없습니다.");

		if (authenticatedUserId <= 0) {
			throw new IllegalArgumentException("authenticatedUserId는 1 이상이어야 합니다.");
		}
		if (unitId <= 0) {
			throw new IllegalArgumentException("unitId는 1 이상이어야 합니다.");
		}

		boolean hasAccess = membershipRepository.existsActiveMembership(conn, authenticatedUserId, unitId);
		if (!hasAccess) {
			throw new SecurityException("해당 유닛의 공지사항을 조회할 권한이 없습니다.");
		}

		return noticeRepository.listNotice(conn, unitId);

	}

	public List<DNoticeDTO> listNotice(long authenticatedUserId, long unitId)
			throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			return listNotice(conn, authenticatedUserId, unitId);
		} finally {
			this.freeConnection(conn);
		}

	}

	/**
	 * 특정 공지 사항을 제거합니다. 작업을 수행하는 actor가 해당 그룹의 관리자 권한을 가지고 있는지 확인을 수행합니다.
	 * 
	 * 삭제가 완료되고, 영향을 받은 행 수를 표시합니다.
	 * 
	 * @param actorUserId
	 * @param noticeId
	 * @return
	 * @throws Exception
	 */
	public boolean deleteNotice(Connection conn, long actorUserId, long noticeId) throws Exception {

		try {

			// TODO noticeId가 존재하는지 확인

			Optional<DNoticeDTO> oNotice = noticeRepository.getNotice(conn, noticeId);
			if (oNotice.isEmpty())
				throw new Exception("그런 공지 사항 게시글은 존재하지 않습니다.");

			DNoticeDTO notice = oNotice.get();

			// TODO noticeId의 대상 관리 유닛 조회
			long unitId = notice.getManagementUnitId();
			if (!isActiveAdmin(conn, actorUserId, unitId)) {
				throw new SecurityException("해당 Unit의 ACTIVE ADMIN만 공지사항을 삭제할 수 있습니다.");
			}

			// TODO 대상 관리 유닛의 관리자에 userId가 있는지 확인 (관리자 여부)
			if (membershipService.isAdminByUserId(conn, actorUserId, unitId) == false)
				throw new Exception("이 유닛의 관리자만 게시글을 제거할 수 있습니다.");

			return noticeRepository.delNotice(conn, noticeId) == 1;

		} catch (SQLException e) {
			throw new Exception("Internal Server Error : " + e.getMessage());
		}
	}

	public boolean deleteNotice(long actorMembershipId, long noticeId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			boolean result =  deleteNotice(conn, actorMembershipId, noticeId);


			this.commit(conn);
			return result;
			
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	}

	private boolean isActiveAdmin(Connection conn, long userId, long unitId) throws SQLException {
		if (userId <= 0 || unitId <= 0) {
			throw new IllegalArgumentException("사용자 ID와 Unit ID는 양수여야 합니다.");
		}
		return membershipRepository.existsActiveMembership(conn, userId, unitId)
				&& membershipRepository.isAdminByUserId(conn, userId, unitId);
	}

	public boolean isActiveAdmin(long userId, long unitId) throws Exception {
		Connection conn = null;
		try {
			conn = getConnection();
			return isActiveAdmin(conn, userId, unitId);
		} finally {
			freeConnection(conn);
		}
	}

	/** 요청 Unit과 공지 소속을 같은 트랜잭션에서 확인한 뒤 기존 삭제 정책을 적용한다. */
	public boolean deleteNotice(long userId, long unitId, long noticeId) throws Exception {
		if (userId <= 0 || unitId <= 0 || noticeId <= 0) {
			throw new IllegalArgumentException("ID는 양수여야 합니다.");
		}
		Connection conn = null;
		try {
			conn = getConnection();
			if (!unitRepository.lockActiveUnitById(conn, unitId)
					|| !isActiveAdmin(conn, userId, unitId)) {
				throw new SecurityException("해당 Unit의 ACTIVE ADMIN만 공지사항을 삭제할 수 있습니다.");
			}
			DNoticeDTO notice = noticeRepository.getNotice(conn, noticeId)
					.orElseThrow(() -> new IllegalStateException("존재하지 않는 공지사항입니다."));
			if (notice.getManagementUnitId() != unitId) {
				throw new SecurityException("해당 Unit의 공지사항이 아닙니다.");
			}
			if (!deleteNotice(conn, userId, noticeId)) {
				throw new IllegalStateException("공지사항이 이미 삭제되었거나 변경되었습니다.");
			}
			commit(conn);
			return true;
		} catch (Exception exception) {
			if (conn != null) rollback(conn);
			throw exception;
		} finally {
			freeConnection(conn);
		}
	}
}
