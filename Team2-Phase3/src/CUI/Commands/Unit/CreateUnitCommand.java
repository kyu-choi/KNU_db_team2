package CUI.Commands.Unit;

import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;

public class CreateUnitCommand extends CommandBase{

	public CreateUnitCommand(Scanner sc) {
		super(3,"새 관리 유닛 생성",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
		String[] answers = new MultipleReader(scanner, new String[] {
			"생성하려는 유닛 이름을 입력하세요.",
			"유닛 설명을 입력하세요.",
			"원하는 초대 코드를 입력하세요. "
		}).run();

		try {
			String inviteCode = getAppContainer().getUnitService().createUnit(this.getFormMemory().getUserID(), answers[0],answers[1],answers[2]);
			
			System.out.println("성공적으로 유닛을 생성했습니다.");
			System.out.println("그룹 정보 " + inviteCode);
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
		
		return true;
		

	}

	
}
