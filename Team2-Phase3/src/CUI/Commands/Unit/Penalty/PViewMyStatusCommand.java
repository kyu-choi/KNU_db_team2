package CUI.Commands.Unit.Penalty;

import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DResourceDTO;

public class PViewMyStatusCommand extends CommandBase{

	public PViewMyStatusCommand(Scanner sc) {
		super(1,"내 제재 기록 보기",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		System.out.println("내 제재 기록을 조회합니다.");
		
		try {
			List<DPenaltyDTO> penalties = this.getAppContainer().getPenaltyService().listPenalty(this.getFormMemory().getUserID(),this.getFormMemory().getSelectedManagementUnitID());

			System.out.printf("%-30s","기록 번호");
			System.out.print("|");
			System.out.printf("%-30s","벌점");
			System.out.print("|");
			System.out.printf("%-30s","처리 일시");
			System.out.print("|");
			System.out.printf("%-30s","사유");
			System.out.print("|");
			System.out.printf("%-30s","관련 대여 항목");

			System.out.println();
			
			for(DPenaltyDTO penalty : penalties) {

				System.out.printf("%-30s",penalty.getPenaltyId());
				System.out.print("|");
				System.out.printf("%-30s",penalty.getPointDelta());
				System.out.print("|");
				System.out.printf("%-30s",penalty.getProcessedAt());
				System.out.print("|");
				System.out.printf("%-30s",penalty.getReason());
				System.out.print("|");
				System.out.printf("%-30s",penalty.getLoanId() ==null?"없음":penalty.getLoanId());
				System.out.println();
				
				
			}
		} catch (Exception e) {
			System.out.println("오류 : " +e.getMessage());
		}
		
		
		
		
		return true;

	}

	
}
