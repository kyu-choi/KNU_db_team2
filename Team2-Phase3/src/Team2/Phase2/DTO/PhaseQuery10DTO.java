package Team2.Phase2.DTO;


public class PhaseQuery10DTO {
	private int userId;
	private String userName;
	public PhaseQuery10DTO(int userId, String userName) {
		super();
		this.userId = userId;
		this.userName = userName;
	}
	public int getUserId() {
		return userId;
	}
	public String getUserName() {
		return userName;
	}
}

