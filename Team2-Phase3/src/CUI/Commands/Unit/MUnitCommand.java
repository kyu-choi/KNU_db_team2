package CUI.Commands.Unit;

import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Commands.CommandSelector;

public class MUnitCommand extends CommandBase{

	public MUnitCommand(Scanner sc) {
		
		super(2, "관리 유닛 메뉴",sc);
		
	}
	
	@Override
	public boolean isShow() {
		
		//로그인 중이 아니면 이 유닛 메뉴는 표시하지 않습니다.
		if(this.getFormMemory().isLogin())
			return true;
		
		return false;
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub

		CommandSelector commandSelector = new CommandSelector(scanner);
		
		try {
			commandSelector.addCommandListener(new ListUnitCommand(scanner));
			commandSelector.addCommandListener(new MyListUnitCommand(scanner));
			commandSelector.addCommandListener(new CreateUnitCommand(scanner));
			commandSelector.addCommandListener(new JoinUnitCommand(scanner));
			commandSelector.addCommandListener(new SelectUnitCommand(scanner));
			
		}catch(Exception ea) {
			System.out.println("알 수 없는 시스템 오류입니다.");
		}
		
		while(true) {

			System.out.println();
			System.out.println("-------- 관리 유닛 메뉴 ---------");
			System.out.println("자원 관리의 그룹, 관리 유닛 메뉴입니다.");
			System.out.println("작업하려는 동작을 선택하십시오.");
			

			/**
			 * 사용자가 작업 중단을 요청한 경우 현재 반복을 중단합니다.
			 */
			if(commandSelector.run()==false)
				break;
			
		}
		
		return true;
		
		

	}

	
}
