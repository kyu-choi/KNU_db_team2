package CUI.Commands.Unit;

import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;
import Team2.DTO.DUnitDTO;

public class MyListUnitCommand extends CommandBase{

	public MyListUnitCommand(Scanner sc) {
		super(2,"현재 내가 가입한 유닛 목록 조회",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		

		try {
			List<DUnitDTO> units= getAppContainer().getUnitService().listUnits(this.getFormMemory().getUserID());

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
		}
		
		
		
		
		return true;
		

	}

	
}
