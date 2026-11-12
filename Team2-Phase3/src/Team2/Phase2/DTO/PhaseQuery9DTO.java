package Team2.Phase2.DTO;


public class PhaseQuery9DTO {
	private int unitId;
	private String unitName;
	private int returnedLoanCount;
	public PhaseQuery9DTO(int unitId, String unitName, int returnedLoanCount) {
		super();
		this.unitId = unitId;
		this.unitName = unitName;
		this.returnedLoanCount = returnedLoanCount;
	}
	public int getUnitId() {
		return unitId;
	}
	public String getUnitName() {
		return unitName;
	}
	public int getReturnedLoanCount() {
		return returnedLoanCount;
	}
}