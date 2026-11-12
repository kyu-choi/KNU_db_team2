package Team2.Phase2.DTO;

import java.time.LocalDateTime;

public class PhaseQuery11DTO {

	private long penaltyId;
	private long pointDelta;
	private String reason;
	private long ProcessorMembershipId;
	private Long loanId;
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
	public long getProcessorMembershipId() {
		return ProcessorMembershipId;
	}
	public void setProcessorMembershipId(long processorMembershipId) {
		ProcessorMembershipId = processorMembershipId;
	}
	public Long getLoanId() {
		return loanId;
	}
	public void setLoanId(Long loanId) {
		this.loanId = loanId;
	}
	public PhaseQuery11DTO(long penaltyId, long pointDelta, String reason, 
			long processorMembershipId, Long loanId) {
		super();
		this.penaltyId = penaltyId;
		this.pointDelta = pointDelta;
		this.reason = reason;
		ProcessorMembershipId = processorMembershipId;
		this.loanId = loanId;
	}
}

