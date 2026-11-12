package Team2.Phase2;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import Team2.DTO.DMembershipDTO;
import Team2.DTO.DReservationDTO;
import Team2.Global.DatabasePool;
import Team2.Phase2.DTO.PhaseQuery10DTO;
import Team2.Phase2.DTO.PhaseQuery11DTO;
import Team2.Phase2.DTO.PhaseQuery1DTO;
import Team2.Phase2.DTO.PhaseQuery2DTO;
import Team2.Phase2.DTO.PhaseQuery3DTO;
import Team2.Phase2.DTO.PhaseQuery4DTO;
import Team2.Phase2.DTO.PhaseQuery5DTO;
import Team2.Phase2.DTO.PhaseQuery6DTO;
import Team2.Phase2.DTO.PhaseQuery7DTO;
import Team2.Phase2.DTO.PhaseQuery8DTO;
import Team2.Phase2.DTO.PhaseQuery9DTO;
import Team2.Repository.LoanRepository;
import Team2.Repository.MembershipRepository;
import Team2.Repository.ReservationRepository;
import Team2.Repository.ResourceRepository;
import Team2.Repository.RestrictionRepository;
import Team2.Service.ServiceBase;

public class PhaseService extends ServiceBase {

	public static final int DEFAULT_MINIMUM_RESERVATION_COUNT = 2;

	private final PhaseRepository phaseRepository;

	public PhaseService(DatabasePool dbPool, PhaseRepository phaseRepository) {
		super(dbPool);
		this.phaseRepository = Objects.requireNonNull(phaseRepository, "phaseRepository는 null일 수 없습니다.");
	}

	// 1번 쿼리
	private List<PhaseQuery1DTO> getQuery1AvailableResources(Connection conn, Long unitId, String resourceType)
			throws Exception {

		validateConnection(conn);
		validateOptionalId(unitId, "unitId");
		validateResourceType(resourceType);
		return phaseRepository.findAvailableResources(conn, unitId, resourceType);

	}

	public List<PhaseQuery1DTO> getQuery1AvailableResources(Long unitId, String resourceType) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery1AvailableResources(conn, unitId, resourceType);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 2번 쿼리
	private List<PhaseQuery2DTO> getQuery2(Connection conn, Long managementUnitId) throws Exception {

		validateConnection(conn);
		validateOptionalId(managementUnitId, "managementUnitId");
		return phaseRepository.query2(conn, managementUnitId);

	}

	public List<PhaseQuery2DTO> getQuery2(Long managementUnitId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery2(conn, managementUnitId);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 3번 쿼리
	private List<PhaseQuery3DTO> getQuery3ReservationCountsByUnit(Connection conn, Long unitId) throws Exception {

		validateConnection(conn);
		validateOptionalId(unitId, "unitId");
		return phaseRepository.countReservationsByUnit(conn, unitId);

	}

	public List<PhaseQuery3DTO> getQuery3ReservationCountsByUnit(Long unitId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery3ReservationCountsByUnit(conn, unitId);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 4번 쿼리
	private List<PhaseQuery4DTO> getQuery4(Connection conn, boolean isAsending) throws Exception {

		validateConnection(conn);
		return phaseRepository.query4(conn, isAsending);

	}

	public List<PhaseQuery4DTO> getQuery4(boolean isAsending) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery4(conn, isAsending);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 5번 쿼리
	private List<PhaseQuery5DTO> getQuery5MembershipsWithReservations(Connection conn, Long userId) throws Exception {

		validateConnection(conn);
		validateOptionalId(userId, "userId");
		return phaseRepository.findMembershipsWithReservations(conn, userId);

	}

	public List<PhaseQuery5DTO> getQuery5MembershipsWithReservations(Long userId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery5MembershipsWithReservations(conn, userId);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 6번 쿼리
	private List<PhaseQuery6DTO> getQuery6(Connection conn, String userStatus) throws Exception {

		validateConnection(conn);
		String normalizedUserStatus = normalizeUserStatus(userStatus);
		return phaseRepository.query6(conn, normalizedUserStatus);

	}

	public List<PhaseQuery6DTO> getQuery6(String userStatus) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery6(conn, userStatus);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 7번 쿼리
	public List<PhaseQuery7DTO> getQuery7FrequentlyReservedResources(Connection conn) throws Exception {

		return getQuery7FrequentlyReservedResources(conn, DEFAULT_MINIMUM_RESERVATION_COUNT);

	}

	private List<PhaseQuery7DTO> getQuery7FrequentlyReservedResources(Connection conn, int minimumCount)
			throws Exception {


		validateConnection(conn);
		if (minimumCount < 1) {
			throw new IllegalArgumentException("minimumCount는 1 이상이어야 합니다.");
		}
		return phaseRepository.findFrequentlyReservedResources(conn, minimumCount);

	}

	public List<PhaseQuery7DTO> getQuery7FrequentlyReservedResources(int minimumCount) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery7FrequentlyReservedResources(conn, minimumCount);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 8번 쿼리
	private List<PhaseQuery8DTO> getQuery8LoanHistory(Connection conn, Long unitId) throws Exception {

		validateConnection(conn);
		validateOptionalId(unitId, "unitId");
		return phaseRepository.findLoanHistory(conn, unitId);

	}

	public List<PhaseQuery8DTO> getQuery8LoanHistory(Long unitId) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery8LoanHistory(conn, unitId);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 9번 쿼리
	private List<PhaseQuery9DTO> getQuery9(Connection conn, String returnStatus) throws Exception {

		validateConnection(conn);
		String normalizedReturnStatus = normalizeReturnStatus(returnStatus);
		return phaseRepository.query9(conn, normalizedReturnStatus);

	}

	public List<PhaseQuery9DTO> getQuery9(String returnStatus) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery9(conn, returnStatus);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 10번 쿼리
	private List<PhaseQuery10DTO> getQuery10(Connection conn, LocalDateTime standardDate) throws Exception {

		validateConnection(conn);
		return phaseRepository.query10(conn, standardDate);

	}

	public List<PhaseQuery10DTO> getQuery10(LocalDateTime standardDate) throws Exception {

		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery10(conn, standardDate);

		} finally {
			this.freeConnection(conn);
		}

	}

	// 11번 쿼리
	private List<PhaseQuery11DTO> getQuery11(Connection conn, long membershipId) throws Exception {

		validateConnection(conn);
		return phaseRepository.query11(conn, membershipId);

	}

	public List<PhaseQuery11DTO> getQuery11( long membershipId) throws Exception {
		Connection conn = null;
		try {
			conn = this.getConnection();

			return getQuery11(conn, membershipId);

		} finally {
			this.freeConnection(conn);
		}

	}

	private void validateConnection(Connection conn) {
		Objects.requireNonNull(conn, "conn은 null일 수 없습니다.");
	}

	private void validateOptionalId(Long id, String fieldName) {
		if (id != null && id <= 0) {
			throw new IllegalArgumentException(fieldName + "는 1 이상이어야 합니다.");
		}
	}

	private String normalizeUserStatus(String userStatus) {
		if (userStatus == null) {
			return null;
		}
		if (userStatus.equalsIgnoreCase("ACTIVE")) {
			return "ACTIVE";
		}
		if (userStatus.equalsIgnoreCase("SUSPENDED")) {
			return "SUSPENDED";
		}
		if (userStatus.equalsIgnoreCase("WITHDRAWN")) {
			return "WITHDRAWN";
		}
		throw new IllegalArgumentException("userStatus은 ACTIVE,SUSPENDED,WITHDRAWN 여야 합니다.");

	}

	private String normalizeReturnStatus(String returnStatus) {
		if (returnStatus == null) {
			return null;
		}
		if (returnStatus.equalsIgnoreCase("NOT_RETURNED")) {
			return "NOT_RETURNED";
		}
		if (returnStatus.equalsIgnoreCase("RETURNED")) {
			return "RETURNED";
		}
		throw new IllegalArgumentException("returnStatus은 NOT_RETURNED,RETURNED 여야 합니다.");

	}

	private void validateResourceType(String resourceType) {
		if (resourceType == null) {
			return;
		}
		if (!"SPACE".equals(resourceType) && !"EQUIPMENT".equals(resourceType)) {
			throw new IllegalArgumentException("resourceType은 SPACE 또는 EQUIPMENT여야 합니다.");
		}
	}

}
