package Team2.Phase2.DTO;

/** Q7: 최소 예약 횟수 이상 예약된 자원 조회 결과. */
public class PhaseQuery7DTO {
    private final long resourceId;
    private final String name;
    private final String resourceType;
    private final long reservationCount;

    public PhaseQuery7DTO(
            long resourceId,
            String name,
            String resourceType,
            long reservationCount) {
        this.resourceId = resourceId;
        this.name = name;
        this.resourceType = resourceType;
        this.reservationCount = reservationCount;
    }

    public long getResourceId() {
        return resourceId;
    }

    public String getName() {
        return name;
    }

    public String getResourceType() {
        return resourceType;
    }

    public long getReservationCount() {
        return reservationCount;
    }
}
