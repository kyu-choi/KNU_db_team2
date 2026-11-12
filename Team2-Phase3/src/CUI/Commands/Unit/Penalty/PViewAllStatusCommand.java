package CUI.Commands.Unit.Penalty;

import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DResourceDTO;

public class PViewAllStatusCommand extends CommandBase{

	public PViewAllStatusCommand(Scanner sc) {
		super(2,"*관리자용* 그룹의 모든 제재 기록 보기",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();

		try {
			if (!getAppContainer().getMembershipService().isAdminByUserId(
					getFormMemory().getUserID(), getFormMemory().getSelectedManagementUnitID())) {
				System.out.println("[오류] 관리자 권한이 필요합니다.");
				return true;
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("[시스템 오류] 관리자 권한 확인 중 오류가 발생했습니다.");
			return true;
		}

		System.out.println("해당 그룹의 제재 기록을 조회합니다.");
		
		try {
			List<DPenaltyDTO> penalties = this.getAppContainer().getPenaltyService().listPenaltyByManagementUnitId(this.getFormMemory().getUserID(), this.getFormMemory().getSelectedManagementUnitID());

			System.out.printf("%-30s","기록 번호");
			System.out.print("|");
			System.out.printf("%-30s","대상 Membership ID");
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
				System.out.printf("%-30s",penalty.getPenalizedMembershipId());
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
			if (e.getMessage() != null && !e.getMessage().startsWith("Internal Server Error")) {
				System.out.println("[오류] " + e.getMessage());
			} else {
				e.printStackTrace();
				System.out.println("[시스템 오류] 페널티 기록 조회 중 오류가 발생했습니다.");
			}
		}
		
		
		
		
		return true;

	}

	
}
