package Team2.DTO;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class DUnitDTO {
	
		
		private long unitID;
		private String name;
		private String description;
		private LocalDateTime createdAt;
		private String unitStatus;
		private String inviteCode;
		private long creatorUserId;
		
		public DUnitDTO(long unitID, String name, String description, LocalDateTime createdAt, String unitStatus, String inviteCode, long creatorUserId) {
			super();
			this.unitID=unitID;
			this.name=name;
			this.description=description;
			this.createdAt =createdAt;
			this.unitStatus=unitStatus;
			this.inviteCode=inviteCode;
			this.creatorUserId=creatorUserId;
			
		}

		public long getUnitID() {
			return unitID;
		}

		public void setUnitID(long unitID) {
			this.unitID = unitID;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getDescription() {
			return description;
		}

		public void setDescription(String description) {
			this.description = description;
		}

		public LocalDateTime getCreatedAt() {
			return createdAt;
		}

		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}

		public String getUnitStatus() {
			return unitStatus;
		}

		public void setUnitStatus(String unitStatus) {
			this.unitStatus = unitStatus;
		}

		public String getInviteCode() {
			return inviteCode;
		}

		public void setInviteCode(String inviteCode) {
			this.inviteCode = inviteCode;
		}

		public long getCreatorUserId() {
			return creatorUserId;
		}

		public void setCreatorUserId(long creatorUserId) {
			this.creatorUserId = creatorUserId;
		}
		
	
	
}
