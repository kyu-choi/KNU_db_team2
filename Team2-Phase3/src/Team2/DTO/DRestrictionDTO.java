package Team2.DTO;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class DRestrictionDTO {
	private long restrictionId;
	private LocalDateTime BanAt;
	private LocalDateTime unbanAt;
	private String reason;
	private long restrictedMembershipId;
	private long grantorMembershipId;
	public DRestrictionDTO(long restrictionId, LocalDateTime banAt, LocalDateTime unbanAt, String reason,
			long restrictedMembershipId, long grantorMembershipId) {
		super();
		this.restrictionId = restrictionId;
		BanAt = banAt;
		this.unbanAt = unbanAt;
		this.reason = reason;
		this.restrictedMembershipId = restrictedMembershipId;
		this.grantorMembershipId = grantorMembershipId;
	}
	public long getRestrictionId() {
		return restrictionId;
	}
	public void setRestrictionId(long restrictionId) {
		this.restrictionId = restrictionId;
	}
	public LocalDateTime getBanAt() {
		return BanAt;
	}
	public void setBanAt(LocalDateTime banAt) {
		BanAt = banAt;
	}
	public LocalDateTime getUnbanAt() {
		return unbanAt;
	}
	public void setUnbanAt(LocalDateTime unbanAt) {
		this.unbanAt = unbanAt;
	}
	public String getReason() {
		return reason;
	}
	public void setReason(String reason) {
		this.reason = reason;
	}
	public long getRestrictedMembershipId() {
		return restrictedMembershipId;
	}
	public void setRestrictedMembershipId(long restrictedMembershipId) {
		this.restrictedMembershipId = restrictedMembershipId;
	}
	public long getGrantorMembershipId() {
		return grantorMembershipId;
	}
	public void setGrantorMembershipId(long grantorMembershipId) {
		this.grantorMembershipId = grantorMembershipId;
	}
	
}
