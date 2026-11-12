package CUI.Commands.Unit.Resource;

import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;
import Team2.DTO.DResourceDTO;

public class RViewCommand extends CommandBase{

	public RViewCommand(Scanner sc) {
		super(2,"자원 목록 보기",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		

		System.out.println("현재 관리 유닛 " + this.getFormMemory().getSelectedManagementUnitID() +"에 새 자원 목록을 조회합니다.");
		
		try {
			List<DResourceDTO> resources = this.getAppContainer().getResourceService().listResources(this.getFormMemory().getSelectedManagementUnitID());

			System.out.printf("%-30s","자원 ID");
			System.out.print("|");
			System.out.printf("%-30s","자원 이름");
			System.out.print("|");
			System.out.printf("%-30s","자원 종류");
			System.out.print("|");
			System.out.printf("%-30s","위치");
			System.out.print("|");
			System.out.printf("%-30s","상태");
			System.out.println();
			for(DResourceDTO resource : resources) {

				System.out.printf("%-30s",resource.getResourceId());
				System.out.print("|");
				System.out.printf("%-30s",resource.getName());
				System.out.print("|");
				System.out.printf("%-30s",resource.getResourceType());
				System.out.print("|");
				System.out.printf("%-30s",resource.getLocation());
				System.out.print("|");
				System.out.printf("%-30s",resource.getResourceStatus());
				System.out.println();
				
			}
		} catch (Exception e) {
			System.out.println("오류 : " +e.getMessage());
		}

		
		
		return true;

	}

	
}
