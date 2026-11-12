package CUI.Commands.Unit.Loan;

import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Commands.CommandSelector;

public class LoanCommand extends CommandBase{

	public LoanCommand(Scanner sc) {
		super(3,"대여 메뉴",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
		CommandSelector loanCommandSelector = new CommandSelector(getScanner());
		loanCommandSelector.setEnableBack(true);
		
		/**
		 * 	시스템에서 사용할 명령어 리스너들을 동적으로 등록합니다.
		 */
		try {
			loanCommandSelector.addCommandListener(new LReserveCommand(getScanner()));
			loanCommandSelector.addCommandListener(new LReturnCommand(getScanner()));
			loanCommandSelector.addCommandListener(new LReservationCancelCommand(getScanner()));
			loanCommandSelector.addCommandListener(new LReservationListCommand(getScanner()));
			loanCommandSelector.addCommandListener(new LStartLoanCommand(getScanner()));
			loanCommandSelector.addCommandListener(new MyStatusCommand(getScanner()));
		}catch(Exception ea) { 
			System.out.println("알 수 없는 시스템 오류입니다.");
		}		
		
		
		while(true) {

			System.out.println("---------- 대여 메뉴 ----------");
			System.out.println("이 유닛에 속한 자원을 대여하거나 반납하실 수 있습니다.");
			/**
			 * 매 명령 입력마다 시스템에 등록된 모든 명령어의 도움말을 표시합니다.
			 */	
			
			/**
			 * 사용자가 작업 중단을 요청한 경우 현재 반복을 중단합니다.
			 */
			if(loanCommandSelector.run()==false)
				break;
			
		}
		return true;

	}

	
}
