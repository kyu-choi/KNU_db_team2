package CUI;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import CUI.Commands.CommandSelector;
import CUI.Commands.Account.MAccountCommand;
import CUI.Commands.Phase2.MPhase2Command;
import CUI.Commands.System.MProgramExitCommand;
import CUI.Commands.Unit.MUnitCommand;
import CUI.SystemMemory.AppContainer;

public class Main {
/**
 * 사용자 부분
- 회원가입(이름입력으로 회원가입하되, 동명이인때문에 id를 출력하고 기능실행에서 사용하기 OK
- 유닛참여 (기존설계한 무결성 만족) OK 
- 자원예약 (예약취소기능 추가) OK
- 대여/반납 OK
- 공지사항 조회 OK
쿼리 :Q1, Q3, Q5, Q7, Q8

대여 현황 목록 추가...

관리자 부분
- 관리유닛 생성/목록 조회 (생성자를 해당 유닛의 ADMIN 멤버십으로 자동 등록) OK
- 공용자원 등록/목록 조회 OK
- 벌점 부여 
- 이용 제한 설정
- 공지사항 작성( DML DELETE 이용을위해 공지사항 삭제 추가)
쿼리:Q2, Q4, Q6, Q9, Q10
 */
	
	
	/***
	 * 진입점
	 * @param args
	 * @throws Exception 
	 */
	public static void main(String[] args) throws Exception {
		
		new Main().new InstanceMain().main();
		
	}
	
	
	class InstanceMain{
		

		
		public void main() throws Exception {

			AppContainer appContainer = AppContainer.getInstance(); //init
			Runtime.getRuntime().addShutdownHook(new Thread(
					() -> appContainer.getDatabase().closeAll(),
					"database-pool-shutdown"));
			
			
			Scanner sc = new Scanner(System.in);
			
			CommandSelector mainCommandSector = new CommandSelector(sc);
			mainCommandSector.setEnableBack(false);
			
			/**
			 * 	시스템에서 사용할 명령어 리스너들을 동적으로 등록합니다.
			 */
			mainCommandSector.addCommandListener(new MProgramExitCommand(sc));
			mainCommandSector.addCommandListener(new MAccountCommand(sc));
			mainCommandSector.addCommandListener(new MUnitCommand(sc));
			mainCommandSector.addCommandListener(new MPhase2Command(sc));
			
			
			try {
				while(true) {
					
					System.out.println("---------- 대여 서비스 ----------");
					/**
					 * 매 명령 입력마다 시스템에 등록된 모든 명령어의 도움말을 표시합니다.
					 */	
					
					/**
					 * 사용자가 작업 중단을 요청한 경우 현재 반복을 중단합니다.
					 */
					if(mainCommandSector.run()==false)
						break;
					
				}
			} catch (NoSuchElementException e) {
				System.out.println();
				System.out.println("입력이 종료되어 프로그램을 종료합니다.");
			}
			
			
		}
	}
	
	
}
