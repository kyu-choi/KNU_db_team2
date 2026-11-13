package Team2.DTO;

public class DResourceDTO {
	private long resourceId;
	private long managementUnitId;
	private String location;
	private String name;
	private String description;
	private String resourceStatus;
	private String resourceType;
	
	
	public DResourceDTO(long resourceId, String location, String name, String description, String resourceType,String resourceStatus, long managementUnitId) {
		super();
		this.resourceId = resourceId;
		this.location = location;
		this.name = name;
		this.description = description;
		this.resourceType = resourceType;
		this.resourceStatus = resourceStatus;
		this.managementUnitId = managementUnitId;
	}
	

	public String getResourceStatus() {
		return resourceStatus;
	}


	public void setResourceStatus(String resourceStatus) {
		this.resourceStatus = resourceStatus;
	}


	public long getResourceId() {
		return resourceId;
	}

	public void setResourceId(long resourceId) {
		this.resourceId = resourceId;
	}

	public long getManagementUnitId() {
		return managementUnitId;
	}

	public void setManagementUnitId(long managementUnitId) {
		this.managementUnitId = managementUnitId;
	}

	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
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
	public String getResourceType() {
		return resourceType;
	}
	public void setResourceType(String resourceType) {
		this.resourceType = resourceType;
	}
	
}
