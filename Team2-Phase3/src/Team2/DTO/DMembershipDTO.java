package Team2.DTO;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class DMembershipDTO {
	private long membershipId;
	private LocalDateTime joinedAt;
	private String memberRole;
	private String memberStatus;
	private long userId;
	private long managementUnitId;
	public long getMembershipId() {
		return membershipId;
	}
	public void setMembershipId(long membershipId) {
		this.membershipId = membershipId;
	}
	public LocalDateTime getJoinedAt() {
		return joinedAt;
	}
	public void setJoinedAt(LocalDateTime joinedAt) {
		this.joinedAt = joinedAt;
	}
	public String getMemberRole() {
		return memberRole;
	}
	public void setMemberRole(String memberRole) {
		this.memberRole = memberRole;
	}
	public String getMemberStatus() {
		return memberStatus;
	}
	public void setMemberStatus(String memberStatus) {
		this.memberStatus = memberStatus;
	}
	public long getUserId() {
		return userId;
	}
	public void setUserId(long userId) {
		this.userId = userId;
	}
	public long getManagementUnitId() {
		return managementUnitId;
	}
	public void setManagementUnitId(long managementUnitId) {
		this.managementUnitId = managementUnitId;
	}
	public DMembershipDTO(long membershipId, LocalDateTime joinedAt, String memberRole, String memberStatus, long userId,
			long managementUnitId) {
		super();
		this.membershipId = membershipId;
		this.joinedAt = joinedAt;
		this.memberRole = memberRole;
		this.memberStatus = memberStatus;
		this.userId = userId;
		this.managementUnitId = managementUnitId;
	}

}
