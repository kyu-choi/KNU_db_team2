package Team2.DTO;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class DPenaltyDTO {
	private long penaltyId;
	private long pointDelta;
	private String reason;
	private LocalDateTime processedAt;
	private long PenalizedMembershipId;
	private long ProcessorMembershipId;
	private Integer loanId;
	public long getPenaltyId() {
		return penaltyId;
	}
	public void setPenaltyId(long penaltyId) {
		this.penaltyId = penaltyId;
	}
	public long getPointDelta() {
		return pointDelta;
	}
	public void setPointDelta(long pointDelta) {
		this.pointDelta = pointDelta;
	}
	public String getReason() {
		return reason;
	}
	public void setReason(String reason) {
		this.reason = reason;
	}
	public LocalDateTime getProcessedAt() {
		return processedAt;
	}
	public void setProcessedAt(LocalDateTime processedAt) {
		this.processedAt = processedAt;
	}
	public long getPenalizedMembershipId() {
		return PenalizedMembershipId;
	}
	public void setPenalizedMembershipId(long penalizedMembershipId) {
		PenalizedMembershipId = penalizedMembershipId;
	}
	public long getProcessorMembershipId() {
		return ProcessorMembershipId;
	}
	public void setProcessorMembershipId(long processorMembershipId) {
		ProcessorMembershipId = processorMembershipId;
	}
	public Integer getLoanId() {
		return loanId;
	}
	public void setLoanId(Integer loanId) {
		this.loanId = loanId;
	}
	public DPenaltyDTO(long penaltyId, long pointDelta, String reason, LocalDateTime processedAt, long penalizedMembershipId,
			long processorMembershipId, Integer loanId) {
		super();
		this.penaltyId = penaltyId;
		this.pointDelta = pointDelta;
		this.reason = reason;
		this.processedAt = processedAt;
		PenalizedMembershipId = penalizedMembershipId;
		ProcessorMembershipId = processorMembershipId;
		this.loanId = loanId;
	}
	
}
