package Team2.DTO;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class DNoticeDTO {

	private long noticeId;
	private String title;
	private String content;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	long membershipId;
	long managementUnitId;
	
	public DNoticeDTO(long noticeId, String title, String content, LocalDateTime createdAt, LocalDateTime updatedAt,
			long membershipId, long managementUnitId) {
		super();
		this.noticeId = noticeId;
		this.title = title;
		this.content = content;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.membershipId = membershipId;
		this.managementUnitId = managementUnitId;
	}
	public long getNoticeId() {
		return noticeId;
	}
	public void setNoticeId(long noticeId) {
		this.noticeId = noticeId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
	public long getMembershipId() {
		return membershipId;
	}
	public void setMembershipId(long membershipId) {
		this.membershipId = membershipId;
	}
	public long getManagementUnitId() {
		return managementUnitId;
	}
	public void setManagementUnitId(long managementUnitId) {
		this.managementUnitId = managementUnitId;
	}
	
}
