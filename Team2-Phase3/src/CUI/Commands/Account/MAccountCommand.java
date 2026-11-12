package CUI.Commands.Account;

import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Commands.CommandSelector;
public class MAccountCommand extends CommandBase{

	public MAccountCommand(Scanner sc) {
		super(1, "계정 메뉴",sc);
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		

		CommandSelector commandSelector = new CommandSelector(scanner);
		try {
			commandSelector.addCommandListener(new RegisterCommand(scanner));
			commandSelector.addCommandListener(new LoginCommand(scanner));
			
		}catch(Exception ea) {
			System.out.println("알 수 없는 시스템 오류입니다.");
		}
		
		while(true) {

			System.out.println();
			System.out.println("-------- 계정 메뉴 ---------");
			System.out.println("현재 로그인 여부 : " + (this.getFormMemory().isLogin()?"예(" + this.getFormMemory().getUserID() +")" : "아니요" ));
			System.out.println("가입하거나 로그인할 수 있습니다.");
			System.out.println("실제 개인 정보를 제출하지 마십시오.");
			
			
			/**
			 * 사용자가 작업 중단을 요청한 경우 현재 반복을 중단합니다.
			 */
			if(commandSelector.run()==false)
				break;
			
		}
		
		return true;
		
		

	}

	
}
