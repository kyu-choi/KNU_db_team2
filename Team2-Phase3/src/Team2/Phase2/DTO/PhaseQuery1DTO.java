package Team2.Phase2.DTO;

/** Q1: 사용 가능한 자원 조회 결과. */
public class PhaseQuery1DTO {
    private final long resourceId;
    private final String name;
    private final String resourceType;

    public PhaseQuery1DTO(long resourceId, String name, String resourceType) {
        this.resourceId = resourceId;
        this.name = name;
        this.resourceType = resourceType;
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
}
