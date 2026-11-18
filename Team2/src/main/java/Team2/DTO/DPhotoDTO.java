package Team2.DTO;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class DPhotoDTO {
	private long loanId;
	private long photoNo;
	private String photoPath;

	private LocalDateTime createdAt;
	public DPhotoDTO(long loanId, long photoNo, String photoPath, LocalDateTime createdAt) {
		super();
		this.loanId = loanId;
		this.photoNo = photoNo;
		this.photoPath = photoPath;
		this.createdAt = createdAt;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	public long getLoanId() {
		return loanId;
	}
	public void setLoanId(long loanId) {
		this.loanId = loanId;
	}
	public long getPhotoNo() {
		return photoNo;
	}
	public void setPhotoNo(long photoNo) {
		this.photoNo = photoNo;
	}
	public String getPhotoPath() {
		return photoPath;
	}
	public void setPhotoPath(String photoPath) {
		this.photoPath = photoPath;
	}
	public DPhotoDTO(long loanId, long photoNo, String photoPath) {
		super();
		this.loanId = loanId;
		this.photoNo = photoNo;
		this.photoPath = photoPath;
	}
	
}
