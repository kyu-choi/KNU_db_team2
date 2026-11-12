package CUI.Commands.Unit;

import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;
import Team2.DTO.DUnitDTO;

public class ListUnitCommand extends CommandBase{

	public ListUnitCommand(Scanner sc) {
		super(1,"개설된 관리 유닛 목록 조회",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		

		try {
			List<DUnitDTO> units= getAppContainer().getUnitService().listUnits();

			System.out.printf("%-30s","유닛 ID");
			System.out.print("|");
			System.out.printf("%-30s","유닛 이름");
			System.out.print("|");
			System.out.printf("%-30s","유닛 설명");
			System.out.println();
			
			for(DUnitDTO unit : units) {
				System.out.printf("%-30s",unit.getUnitID());
				System.out.print("|");
				System.out.printf("%-30s",unit.getName());
				System.out.print("|");
				System.out.printf("%-30s",unit.getDescription());
				System.out.println();
			}
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			System.out.println("오류 : " + e.getMessage());
		}
		
		
		
		
		return true;
		

	}

	
}
