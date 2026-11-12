package CUI.SystemMemory;

public class FormMemory {

	
	//내부 UserIndex
	private long userID=-1;
	private String userName;
	
	public long getUserID() {
		return userID;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserID(long userId2) {
		this.userID = userId2;
		this.userName = null;
	}
	public void setLoginUser(long userId, String userName) {
		this.userID = userId;
		this.userName = userName;
	}
	public void setLogout() {
		this.userID=-1;
		this.userName=null;
	}
	public boolean isLogin() {
		return this.userID!=-1;
	}
	public String getLoginUserDisplay() {
		if (!isLogin()) {
			return "비로그인";
		}
		if (userName == null || userName.isBlank()) {
			return "ID: " + userID;
		}
		return userName + " | ID: " + userID;
	}
	
	
	private long selectedManagementUnitID=-1;
	private long selectedMembershipID=-1;
	

	public long getSelectedManagementUnitID() {
		return selectedManagementUnitID;
	}
	
	@Deprecated(forRemoval = true)
	public long getSelectedMembershipId() {
		return this.selectedMembershipID;
	}
	public void setSelectedManagementUnitID(long selectedManagementUnitID, long userMembershipId) {
		this.selectedManagementUnitID = selectedManagementUnitID;
		this.selectedMembershipID=userMembershipId;
	}
	
	
	
}
