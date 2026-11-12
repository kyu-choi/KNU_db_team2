package Team2.Phase2.DTO;

/** Q3: 관리 유닛별 전체 예약 건수 조회 결과. */
public class PhaseQuery3DTO {
    private final long unitId;
    private final String unitName;
    private final long reservationCount;

    public PhaseQuery3DTO(long unitId, String unitName, long reservationCount) {
        this.unitId = unitId;
        this.unitName = unitName;
        this.reservationCount = reservationCount;
    }

    public long getUnitId() {
        return unitId;
    }

    public String getUnitName() {
        return unitName;
    }

    public long getReservationCount() {
        return reservationCount;
    }
}
