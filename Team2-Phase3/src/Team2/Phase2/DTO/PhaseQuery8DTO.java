package Team2.Phase2.DTO;

import java.time.LocalDateTime;

/** Q8: 전체 자원 대여 이력 조회 결과. */
public class PhaseQuery8DTO {
    private final String resourceName;
    private final LocalDateTime startedDate;
    private final String userName;
    private final String unitName;

    public PhaseQuery8DTO(
            String resourceName,
            LocalDateTime startedDate,
            String userName,
            String unitName) {
        this.resourceName = resourceName;
        this.startedDate = startedDate;
        this.userName = userName;
        this.unitName = unitName;
    }

    public String getResourceName() {
        return resourceName;
    }

    public LocalDateTime getStartedDate() {
        return startedDate;
    }

    public String getUserName() {
        return userName;
    }

    public String getUnitName() {
        return unitName;
    }
}
