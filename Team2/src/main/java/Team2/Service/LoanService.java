package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import Team2.DTO.DLoanDTO;
import Team2.DTO.DMembershipDTO;
import Team2.DTO.DReservationDTO;
import Team2.Global.DatabasePool;
import Team2.Repository.LoanRepository;
import Team2.Repository.MembershipRepository;
import Team2.Repository.ReservationRepository;

public class LoanService extends ServiceBase {

	private static final String CONFIRMED = "CONFIRMED";
	private static final String NOT_RETURNED = "NOT_RETURNED";
	private static final int MAX_RETURN_DESCRIPTION_LENGTH = 1000;

	private final LoanRepository loanRepository;
	private final ReservationRepository reservationRepository;
	private final MembershipRepository membershipRepository;

	

	public LoanService(DatabasePool dbPool, LoanRepository loanRepository, ReservationRepository reservationRepository,
			MembershipRepository membershipRepository) {
		super(dbPool);

		this.loanRepository = Objects.requireNonNull(loanRepository, "loanRepository는 null일 수 없습니다.");
		this.reservationRepository = Objects.requireNonNull(reservationRepository,
				"reservationRepository는 null일 수 없습니다.");
		this.membershipRepository = Objects.requireNonNull(membershipRepository, "membershipRepository는 null일 수 없습니다.");
	}

	/**
	 * CONFIRMED 예약을 잠근 뒤 예약 구간 안에서 대여를 시작한다.
	 * 
	 * @throws InterruptedException
	 */
	private long createLoan(Connection conn, long authenticatedUserId, long reservationId, LocalDateTime dueAt)
			throws SQLException, InterruptedException {

		validateTransactionalConnection(conn);
		validatePositiveId(authenticatedUserId, "authenticatedUserId");
		validatePositiveId(reservationId, "reservationId");
		if (dueAt == null) {
			throw new IllegalArgumentException("dueAt은 null일 수 없습니다.");
		}

		// 예약 취소와 동일한 행을 먼저 잠가 두 작업을 직렬화한다.
		DReservationDTO reservation = reservationRepository.findReservationByIdForUpdate(conn, reservationId)
				.orElseThrow(() -> new IllegalStateException("존재하지 않는 예약입니다."));

		if (!CONFIRMED.equals(reservation.getReservationStatus())) {
			throw new IllegalStateException("CONFIRMED 예약만 대여할 수 있습니다.");
		}

		DMembershipDTO ownerMembership = membershipRepository.findById(conn, reservation.getMembershipId())
				.orElseThrow(() -> new IllegalStateException("예약자의 멤버십을 찾을 수 없습니다."));
		if (ownerMembership.getUserId() != authenticatedUserId) {
			throw new SecurityException("본인의 예약만 대여할 수 있습니다.");
		}

		if (loanRepository.existsLoanByReservation(conn, reservationId)) {
			throw new IllegalStateException("이미 대여가 생성된 예약입니다.");
		}

		LocalDateTime usageStartedAt = loanRepository.findDatabaseCurrentTime(conn);
		System.out.println("DB 시간 : " + usageStartedAt);
		if (usageStartedAt.isBefore(reservation.getStartAt()) || !usageStartedAt.isBefore(reservation.getEndAt())) {
			throw new IllegalStateException("예약 시작 시각 이상, 종료 시각 미만에만 대여할 수 있습니다.");
		}
		if (!usageStartedAt.isBefore(dueAt)) {
			throw new IllegalArgumentException("반납 예정 시각은 대여 시작 시각보다 늦어야 합니다.");
		}
		if (dueAt.isAfter(reservation.getEndAt())) {
			throw new IllegalArgumentException("반납 예정 시각은 예약 종료 시각을 넘을 수 없습니다.");
		}

		return loanRepository.insertLoan(conn, reservationId, usageStartedAt, dueAt);

	}

	public long createLoan(long authenticatedUserId, long reservationId, LocalDateTime dueAt)
			throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			long result = createLoan(conn, authenticatedUserId, reservationId, dueAt);;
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
	 * 대여 소유자가 아직 반납되지 않은 대여를 한 번만 반납 처리한다.
	 * 
	 * @throws InterruptedException
	 */
	private int returnLoan(Connection conn, long authenticatedUserId, long loanId, String returnDescription)
			throws SQLException, InterruptedException {

		validateTransactionalConnection(conn);
		validatePositiveId(authenticatedUserId, "authenticatedUserId");
		validatePositiveId(loanId, "loanId");
		validateReturnDescription(returnDescription);

		DLoanDTO loan = loanRepository.findLoanByIdForUpdate(conn, loanId)
				.orElseThrow(() -> new IllegalStateException("존재하지 않는 대여입니다."));

		if (!NOT_RETURNED.equals(loan.getReturnStatus())) {
			throw new IllegalStateException("이미 반납된 대여입니다.");
		}

		DReservationDTO reservation = reservationRepository.findReservationById(conn, loan.getReservationId())
				.orElseThrow(() -> new IllegalStateException("대여와 연결된 예약을 찾을 수 없습니다."));

		DMembershipDTO ownerMembership = membershipRepository.findById(conn, reservation.getMembershipId())
				.orElseThrow(() -> new IllegalStateException("예약자의 멤버십을 찾을 수 없습니다."));

		if (ownerMembership.getUserId() != authenticatedUserId) {
			throw new SecurityException("본인의 대여만 반납할 수 있습니다.");
		}

		LocalDateTime returnedAt = loanRepository.findDatabaseCurrentTime(conn);
		if (returnedAt.isBefore(loan.getUsageStartedAt())) {
			throw new IllegalStateException("반납 시각은 대여 시작 시각보다 빠를 수 없습니다.");
		}

		int affectedRows = loanRepository.updateReturn(conn, loanId, returnedAt, returnDescription);
		if (affectedRows != 1) {
			throw new IllegalStateException("대여 상태가 변경되어 반납하지 못했습니다.");
		}
		return affectedRows;
	}

	public int returnLoan(long authenticatedUserId, long loanId, String returnDescription)
			throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();
			int result = returnLoan(conn, authenticatedUserId, loanId, returnDescription);
			
			this.commit(conn);
			return result;
			
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}

	}
	
	

	public Optional<DLoanDTO> getLoanByReservation(Connection conn, long reservationId) throws SQLException{
		
		Optional<DLoanDTO> loan = loanRepository.findLoanByReservationId(conn, reservationId);
		
		 if(loan.isEmpty())
			 throw new IllegalStateException("Loan이 존재하지 않습니다.");
		
		return loan;
		
	}
	public Optional<DLoanDTO> getLoanByReservation(long reservationId) throws Exception{
		Connection conn = null;
		try {
			conn = this.getConnection();
			Optional<DLoanDTO> result = getLoanByReservation(conn, reservationId);
			return result;
			
			
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
		
	}

	public Optional<DLoanDTO> getLoanByLoanId(Connection conn, long loanId) throws SQLException{
		
		Optional<DLoanDTO> loan = loanRepository.findLoanById(conn, loanId);
		
		 if(loan.isEmpty())
			 throw new IllegalStateException("Loan이 존재하지 않습니다.");
		
		return loan;
		
	}
	public Optional<DLoanDTO> getLoanByLoanId(long loanId) throws Exception{
		Connection conn = null;
		try {
			conn = this.getConnection();
			Optional<DLoanDTO> result = getLoanByLoanId(conn, loanId);
			return result;
			
			
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
		
	}
	
	private List<DLoanDTO> listLoanByUserId(Connection conn, long userId, long unitId) throws SQLException{

		 Optional<DMembershipDTO> membership = membershipRepository.getMembershipByUserIdAndUnitId(conn, userId, unitId);	
		 if(membership.isEmpty())
			 throw new IllegalStateException("멤버십이 존재하지 않습니다.");
			 
		return this.loanRepository.listReservationByMembershipId(conn,membership.get().getMembershipId());
		
	}
	public List<DLoanDTO> listLoanByUserId( long userId, long unitId) throws Exception{
		Connection conn = null;
		try {
			conn = this.getConnection();
			List<DLoanDTO> result = listLoanByUserId(conn, userId, unitId);
			return result;
			
			
		}catch(Exception e) {
			this.rollback(conn);
			throw e;
		} finally {
			this.freeConnection(conn);
		}
		
		
		
	}


	private void validateTransactionalConnection(Connection conn) throws SQLException {

		Objects.requireNonNull(conn, "conn은 null일 수 없습니다.");
		if (conn.getAutoCommit()) {
			throw new IllegalStateException("대여 작업은 자동 커밋을 끈 트랜잭션에서 실행해야 합니다.");
		}
	}

	private void validatePositiveId(long id, String fieldName) {
		if (id <= 0) {
			throw new IllegalArgumentException(fieldName + "는 1 이상이어야 합니다.");
		}
	}

	private void validateReturnDescription(String returnDescription) {
		if (returnDescription == null) {
			return;
		}
		int length = returnDescription.codePointCount(0, returnDescription.length());
		if (length > MAX_RETURN_DESCRIPTION_LENGTH) {
			throw new IllegalArgumentException("반납 설명은 " + MAX_RETURN_DESCRIPTION_LENGTH + "자 이하여야 합니다.");
		}
	}
}
