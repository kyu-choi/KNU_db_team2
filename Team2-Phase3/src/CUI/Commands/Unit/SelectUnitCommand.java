package CUI.Commands.Unit;

import java.util.Optional;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Commands.CommandSelector;
import CUI.Commands.Unit.Announce.AnnounceCommand;
import CUI.Commands.Unit.Loan.LoanCommand;
import CUI.Commands.Unit.Member.MemberCommand;
import CUI.Commands.Unit.Penalty.PenaltyCommand;
import CUI.Commands.Unit.Resource.ResourceCommand;
import CUI.Tool.MultipleReader;
import Team2.DTO.DMembershipDTO;


public class SelectUnitCommand extends CommandBase{

	public SelectUnitCommand(Scanner sc) {
		super(5,"관리 유닛 선택(관리) 메뉴",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
		String[] answers = new MultipleReader(scanner, new String[] {
			"선택하려는 유닛 ID을 입력하십시오.",
		}).run();

		String unitID = answers[0];
		
		try {
			long unitId = Integer.parseInt(unitID);
			long userId = getFormMemory().getUserID();
			if(getAppContainer().getMembershipService().isUserByUserId(userId, unitId)==false) {
				System.out.println("현재 로그인한 계정으로 가입한 그룹에만 진입할 수 있습니다.");
				return true;
			}
			
			//관리 유닛 관리 및 정보 페이지로 이동합니다.
			Optional<DMembershipDTO> membership =  getAppContainer().getMembershipService().getMembershipByUserIdAndUnitId(userId, unitId);
			getFormMemory().setSelectedManagementUnitID(unitId, membership.get().getMembershipId());
			
			
		}catch(NumberFormatException ea) {
			System.out.println("잘못된 입력입니다.");
			return true;
		} catch (Exception e) {
			System.out.println("시스템 내부 오류 입니다. " + e.getMessage());
			e.printStackTrace();
			return true;
		}
		
		
		CommandSelector unitCommandSector = new CommandSelector(scanner);
		unitCommandSector.setEnableBack(true);
		

		/**
		 * 	시스템에서 사용할 명령어 리스너들을 동적으로 등록합니다.
		 */
		try {
			unitCommandSector.addCommandListener(new AnnounceCommand(scanner));
			unitCommandSector.addCommandListener(new LoanCommand(scanner));
			unitCommandSector.addCommandListener(new PenaltyCommand(scanner));
			unitCommandSector.addCommandListener(new ResourceCommand(scanner));
			unitCommandSector.addCommandListener(new MemberCommand(scanner));
			
		}catch(Exception ea) {
			System.out.println("알 수 없는 시스템 오류입니다.");
		}
		
		while(true) {
			System.out.println("---------- [" + unitID +"] 관리 유닛 메뉴 ----------");
			System.out.println(unitID + " 유닛에 오신 것을 환영합니다!");
			/**
			 * 매 명령 입력마다 시스템에 등록된 모든 명령어의 도움말을 표시합니다.
			 */	
			
			/**
			 * 사용자가 작업 중단을 요청한 경우 현재 반복을 중단합니다.
			 */
			if(unitCommandSector.run()==false)
				break;
			
		}
		
		return true;
		

	}

	
}
