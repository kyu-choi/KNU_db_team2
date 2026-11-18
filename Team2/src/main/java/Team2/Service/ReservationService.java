package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DReservationDTO;
import Team2.DTO.DResourceDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.LoanRepository;
import Team2.Repository.MembershipRepository;
import Team2.Repository.ReservationRepository;
import Team2.Repository.ResourceRepository;
import Team2.Repository.RestrictionRepository;

/**
 * 자원 예약 생성과 예약 취소의 업무 규칙을 담당한다.
 */
public class ReservationService extends ServiceBase {
	private static final String AVAILABLE = "AVAILABLE";
	private static final String CONFIRMED = "CONFIRMED";

	private final MembershipRepository membershipRepository;
	private final ResourceRepository resourceRepository;
	private final ReservationRepository reservationRepository;
	private final RestrictionRepository restrictionRepository;
	private final LoanRepository loanRepository;

	public ReservationService(DatabasePool dbPool, MembershipRepository membershipRepository,
			ResourceRepository resourceRepository, ReservationRepository reservationRepository,
			RestrictionRepository restrictionRepository, LoanRepository loanRepository) {
		super(dbPool);

		this.membershipRepository = Objects.requireNonNull(membershipRepository, "membershipRepository는 null일 수 없습니다.");
		this.resourceRepository = Objects.requireNonNull(resourceRepository, "resourceRepository는 null일 수 없습니다.");
		this.reservationRepository = Objects.requireNonNull(reservationRepository,
				"reservationRepository는 null일 수 없습니다.");
		this.restrictionRepository = Objects.requireNonNull(restrictionRepository,
				"restrictionRepository는 null일 수 없습니다.");
		this.loanRepository = Objects.requireNonNull(loanRepository, "loanRepository는 null일 수 없습니다.");
	}

	/**
	 * 예약 조건을 검사하고 CONFIRMED 예약을 생성한다. 자원 잠금이 INSERT까지 유지되도록 자동 커밋이 꺼진 Connection이
	 * 필요하다. authenticatedUserId는 UI의 임의 입력이 아니라 현재 사용자 정보에서 전달해야 한다.
	 * 
	 * @throws InterruptedException
	 */
	private long createReservation(Connection conn, long authenticatedUserId, long membershipId, long resourceId,
			LocalDateTime startAt, LocalDateTime endAt) throws SQLException, InterruptedException {

		validateTransactionalConnection(conn);
		validateCreateIds(authenticatedUserId, membershipId, resourceId);
		validateReservationPeriod(startAt, endAt);

		LocalDateTime databaseNow = loanRepository.findDatabaseCurrentTime(conn);
		validateNotPast(startAt, databaseNow);

		DMembershipDTO membership = membershipRepository.findActiveMembershipByIdForUpdate(conn, membershipId)
				.orElseThrow(() -> new IllegalStateException("예약 가능한 ACTIVE 멤버십이 아닙니다."));

		if (membership.getUserId() != authenticatedUserId) {
			throw new SecurityException("본인의 멤버십으로만 예약할 수 있습니다.");
		}

		// 같은 자원의 모든 예약 생성 경로는 이 행 잠금 규칙을 따라야 한다.
		DResourceDTO resource = resourceRepository.findResourceByIdForUpdate(conn, resourceId)
				.orElseThrow(() -> new IllegalStateException("존재하지 않는 자원입니다."));

		if (membership.getManagementUnitId() != resource.getManagementUnitId()) {
			throw new SecurityException("소속 유닛의 자원만 예약할 수 있습니다.");
		}
		if (!AVAILABLE.equals(resource.getResourceStatus())) {
			throw new IllegalStateException("현재 예약할 수 없는 자원입니다.");
		}

		if (restrictionRepository.existsRestrictionForPeriod(conn, membershipId, startAt, endAt)) {
			throw new IllegalStateException("예약 시간과 겹치는 이용 제한이 존재합니다.");
		}

		if (reservationRepository.existsOverlappingReservation(conn, resourceId, startAt, endAt)) {
			throw new IllegalStateException("해당 시간에 이미 확정된 예약이 존재합니다.");
		}

		// 잠금 대기와 검증 중 시간이 경과할 수 있으므로 INSERT 직전에 재검사한다.
		LocalDateTime finalDatabaseNow = loanRepository.findDatabaseCurrentTime(conn);
		validateNotPast(startAt, finalDatabaseNow);

		return reservationRepository.insertReservation(conn, membershipId, resourceId, startAt, endAt);

	}

	public long createReservation(long authenticatedUserId, long membershipId, long resourceId, LocalDateTime startAt,
			LocalDateTime endAt) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			long result= createReservation(conn,authenticatedUserId, membershipId, resourceId, startAt, endAt);


			this.commit(conn);
			return result;
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	}

	/**
	 * 예약 소유자이며 대여가 시작되지 않은 CONFIRMED 예약을 취소한다.
	 * 
	 * @throws InterruptedException
	 */
	private int cancelReservation(Connection conn, long authenticatedUserId, long reservationId)
			throws SQLException, InterruptedException {

		validateTransactionalConnection(conn);
		if (authenticatedUserId <= 0) {
			throw new IllegalArgumentException("authenticatedUserId는 1 이상이어야 합니다.");
		}
		if (reservationId <= 0) {
			throw new IllegalArgumentException("reservationId는 1 이상이어야 합니다.");
		}

		DReservationDTO reservation = reservationRepository.findReservationByIdForUpdate(conn, reservationId)
				.orElseThrow(() -> new IllegalStateException("존재하지 않는 예약입니다."));

		DMembershipDTO ownerMembership = membershipRepository
				.findActiveMembershipByIdForUpdate(conn, reservation.getMembershipId())
				.orElseThrow(() -> new IllegalStateException("ACTIVE 사용자·유닛·멤버십만 예약을 취소할 수 있습니다."));

		if (ownerMembership.getUserId() != authenticatedUserId) {
			throw new SecurityException("본인의 예약만 취소할 수 있습니다.");
		}
		if (!CONFIRMED.equals(reservation.getReservationStatus())) {
			throw new IllegalStateException("이미 취소되었거나 취소할 수 없는 예약입니다.");
		}
		if (loanRepository.existsLoanByReservation(conn, reservationId)) {
			throw new IllegalStateException("대여가 시작된 예약은 취소할 수 없습니다.");
		}

		int affectedRows = reservationRepository.cancelReservation(conn, reservationId);
		if (affectedRows != 1) {
			throw new IllegalStateException("예약 상태가 변경되어 취소하지 못했습니다.");
		}
		return affectedRows;

	}

	public int cancelReservation( long authenticatedUserId, long reservationId)
			throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();
			int result= cancelReservation(conn, authenticatedUserId, reservationId);

			this.commit(conn);
			return result;
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	}
	
	
	private List<DReservationDTO> listReservationsByResourceId(Connection conn, long resourceId) throws SQLException{
		//TODO 요청자가 그룹 소속 되어있는지 확인 필요...
		
		return this.reservationRepository.listReservationByResourceId(conn, resourceId);
		
	}
	public List<DReservationDTO> listReservationsByResourceId( long resourceId) throws Exception{
		
		Connection conn = null;
		try {
			conn = this.getConnection();
			return listReservationsByResourceId(conn, resourceId);

		} finally {
			this.freeConnection(conn);
		}

	}


	
	private List<DReservationDTO> listReservationsByUserId(Connection conn, long userId, long unitId) throws SQLException{
		//TODO 요청자가 그룹 소속 되어있는지 확인 필요...
		
		Optional<DMembershipDTO> res =  membershipRepository.getMembershipByUserIdAndUnitId(conn, userId, unitId);
		if(res.isEmpty())
			throw new IllegalStateException("이 사용자는 이 유닛 멤버가 아닙니다.");
		
		return this.reservationRepository.listReservationByMembership_id(conn, res.get().getMembershipId());
		
	}
	public List<DReservationDTO> listReservationsByUserId(long userId, long unitId) throws Exception{
		
		Connection conn = null;
		try {
			conn = this.getConnection();
			return listReservationsByUserId(conn, userId,unitId);
		} finally {
			this.freeConnection(conn);
		}

	}
	

	private Optional<DReservationDTO> getReservationByReservationId(Connection conn, long reservationId) throws SQLException{
		//TODO 요청자가 그룹 소속 되어있는지 확인 필요...
		
		return this.reservationRepository.findReservationById(conn, reservationId);
	}

	public Optional<DReservationDTO> getReservationByReservationId(long reservationId) throws Exception{
		Connection conn = null;
		try {
			conn = this.getConnection();
			return getReservationByReservationId(conn, reservationId);
		} finally {
			this.freeConnection(conn);
		}
	}
	
	private void validateTransactionalConnection(Connection conn) throws SQLException {
		Objects.requireNonNull(conn, "conn은 null일 수 없습니다.");
		if (conn.getAutoCommit()) {
			throw new IllegalStateException("예약 작업은 자동 커밋을 끈 트랜잭션에서 실행해야 합니다.");
		}
	}

	private void validateCreateIds(long authenticatedUserId, long membershipId, long resourceId) {
		if (authenticatedUserId <= 0) {
			throw new IllegalArgumentException("authenticatedUserId는 1 이상이어야 합니다.");
		}
		if (membershipId <= 0) {
			throw new IllegalArgumentException("membershipId는 1 이상이어야 합니다.");
		}
		if (resourceId <= 0) {
			throw new IllegalArgumentException("resourceId는 1 이상이어야 합니다.");
		}
	}

	private void validateReservationPeriod(LocalDateTime startAt, LocalDateTime endAt) {
		if (startAt == null || endAt == null) {
			throw new IllegalArgumentException("예약 시작 시각과 종료 시각은 null일 수 없습니다.");
		}
		if (!startAt.isBefore(endAt)) {
			throw new IllegalArgumentException("예약 시작 시각은 종료 시각보다 빨라야 합니다.");
		}
	}

	private void validateNotPast(LocalDateTime startAt, LocalDateTime databaseNow) {
		if (startAt.isBefore(databaseNow)) {
			throw new IllegalArgumentException("과거 시각으로 예약할 수 없습니다.");
		}
	}
}
