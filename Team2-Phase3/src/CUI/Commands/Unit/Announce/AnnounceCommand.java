package CUI.Commands.Unit.Announce;

import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Commands.CommandSelector;


public class AnnounceCommand extends CommandBase{

	public AnnounceCommand(Scanner sc) {
		super(1,"공지 게시글 메뉴",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		

		CommandSelector announceCommandSelector = new CommandSelector(getScanner());
		announceCommandSelector.setEnableBack(true);
		
		/**
		 * 	시스템에서 사용할 명령어 리스너들을 동적으로 등록합니다.
		 */
		try {
			announceCommandSelector.addCommandListener(new ADeleteCommand(getScanner()));
			announceCommandSelector.addCommandListener(new AViewCommand(getScanner()));
			announceCommandSelector.addCommandListener(new AWriteCommand(getScanner()));
		}catch(Exception ea) {
			System.out.println("알 수 없는 시스템 오류입니다.");
		}		
		
		while(true) {
			System.out.println("---------- 공지 메뉴 ----------");
			System.out.println("이 유닛에 속한 공지 사항을 조회하거나 편집할 수 있습니다.");
			/**
			 * 매 명령 입력마다 시스템에 등록된 모든 명령어의 도움말을 표시합니다.
			 */	
			
			/**
			 * 사용자가 작업 중단을 요청한 경우 현재 반복을 중단합니다.
			 */
			if(announceCommandSelector.run()==false)
				break;
			
		}
		
		
		return true;

	}

	
}
