package Team2.Phase2.DTO;

public class PhaseQuery4DTO {
	private int managementUnitId;
	private int memberCount;
	public int getManagementUnitId() {
		return managementUnitId;
	}
	public int getMemberCount() {
		return memberCount;
	}
	public PhaseQuery4DTO(int managementUnitId, int memberCount) {
		super();
		this.managementUnitId = managementUnitId;
		this.memberCount = memberCount;
	}
}