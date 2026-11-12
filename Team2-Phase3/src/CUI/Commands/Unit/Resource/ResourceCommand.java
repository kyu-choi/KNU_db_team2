package CUI.Commands.Unit.Resource;

import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Commands.CommandSelector;

public class ResourceCommand extends CommandBase{

	public ResourceCommand(Scanner sc) {
		super(2,"공용자원 메뉴",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
		CommandSelector resourceCommandSelector = new CommandSelector(getScanner());
		resourceCommandSelector.setEnableBack(true);
		
		/**
		 * 	시스템에서 사용할 명령어 리스너들을 동적으로 등록합니다.
		 */
		try {
			resourceCommandSelector.addCommandListener(new RViewCommand(getScanner()));
			resourceCommandSelector.addCommandListener(new RRegistrationCommand(getScanner()));
		}catch(Exception ea) {
			ea.printStackTrace();
			System.out.println("알 수 없는 시스템 오류입니다.");
		}		
		
		
		while(true) {

			System.out.println("---------- 자원 메뉴 ----------");
			System.out.println("이 유닛에 속한 자원 목록을 조회하고 관리할 수 있습니다.");
			/**
			 * 매 명령 입력마다 시스템에 등록된 모든 명령어의 도움말을 표시합니다.
			 */	
			
			/**
			 * 사용자가 작업 중단을 요청한 경우 현재 반복을 중단합니다.
			 */
			if(resourceCommandSelector.run()==false)
				break;
			
		}
		return true;

	}

	
}
