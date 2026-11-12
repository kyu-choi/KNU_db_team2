package Team2.DTO;

import java.time.LocalDateTime;

/**
 * 대여 정보를 계층 사이에서 전달하는 읽기 전용 DTO이다.
 */
public class DLoanDTO {
    private final long loanId;
    private final LocalDateTime usageStartedAt;
    private final LocalDateTime dueAt;
    private final LocalDateTime returnedAt;
    private final String returnStatus;
    private final String returnDescription;
    private final long reservationId;

    public DLoanDTO(
            long loanId,
            LocalDateTime usageStartedAt,
            LocalDateTime dueAt,
            LocalDateTime returnedAt,
            String returnStatus,
            String returnDescription,
            long reservationId) {
        this.loanId = loanId;
        this.usageStartedAt = usageStartedAt;
        this.dueAt = dueAt;
        this.returnedAt = returnedAt;
        this.returnStatus = returnStatus;
        this.returnDescription = returnDescription;
        this.reservationId = reservationId;
    }

    public long getLoanId() {
        return loanId;
    }

    public LocalDateTime getUsageStartedAt() {
        return usageStartedAt;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public String getReturnStatus() {
        return returnStatus;
    }

    public String getReturnDescription() {
        return returnDescription;
    }

    public long getReservationId() {
        return reservationId;
    }
}
