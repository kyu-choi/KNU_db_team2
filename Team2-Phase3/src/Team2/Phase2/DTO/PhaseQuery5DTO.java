package Team2.Phase2.DTO;

/** Q5: 예약 이력이 하나 이상 존재하는 멤버십 조회 결과. */
public class PhaseQuery5DTO {
    private final long membershipId;
    private final long userId;
    private final long managementUnitId;

    public PhaseQuery5DTO(long membershipId, long userId, long managementUnitId) {
        this.membershipId = membershipId;
        this.userId = userId;
        this.managementUnitId = managementUnitId;
    }

    public long getMembershipId() {
        return membershipId;
    }

    public long getUserId() {
        return userId;
    }

    public long getManagementUnitId() {
        return managementUnitId;
    }
}
