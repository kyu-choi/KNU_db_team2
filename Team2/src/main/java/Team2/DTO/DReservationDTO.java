package Team2.DTO;

import java.time.LocalDateTime;

/**
 * 예약 정보를 계층 사이에서 전달하는 읽기 전용 DTO이다.
 */
public class DReservationDTO {
    private final long reservationId;
    private final LocalDateTime requestedAt;
    private final LocalDateTime startAt;
    private final LocalDateTime endAt;
    private final String reservationStatus;
    private final long membershipId;
    private final long resourceId;

    public DReservationDTO(
            long reservationId,
            LocalDateTime requestedAt,
            LocalDateTime startAt,
            LocalDateTime endAt,
            String reservationStatus,
            long membershipId,
            long resourceId) {
        this.reservationId = reservationId;
        this.requestedAt = requestedAt;
        this.startAt = startAt;
        this.endAt = endAt;
        this.reservationStatus = reservationStatus;
        this.membershipId = membershipId;
        this.resourceId = resourceId;
    }

    public long getReservationId() {
        return reservationId;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }

    public String getReservationStatus() {
        return reservationStatus;
    }

    public long getMembershipId() {
        return membershipId;
    }

    public long getResourceId() {
        return resourceId;
    }
}
