package Team2.Phase2.DTO;

public class PhaseQuery2DTO {
	private int resourceId;
	private String resourceName;
	private String creatorName;
	public int getResourceId() {
		return resourceId;
	}
	public String getResourceName() {
		return resourceName;
	}
	public String getCreatorName() {
		return creatorName;
	}
	public PhaseQuery2DTO(int resourceId, String resourceName, String creatorName) {
		super();
		this.resourceId = resourceId;
		this.resourceName = resourceName;
		this.creatorName = creatorName;
	}
}