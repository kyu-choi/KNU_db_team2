package CUI.Commands.Unit.Member;

import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import Team2.DTO.DMembershipDTO;
import Team2.DTO.DPenaltyDTO;

public class MListMemberCommand extends CommandBase{

	public MListMemberCommand(Scanner sc) {
		super(1,"멤버 목록 조회",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		System.out.println("이 유닛에 가입한 멤버 정보를 조회합니다.");
		
		try {
			List<DMembershipDTO> memberships =this.getAppContainer().getMembershipService().listMembershipsByUnitId(this.getFormMemory().getSelectedManagementUnitID());
			
			System.out.printf("%-30s","멤버 고유 번호 ID");
			System.out.print("|");
			System.out.printf("%-30s","가입 일시");
			System.out.print("|");
			System.out.printf("%-30s","멤버 구분");
			System.out.print("|");
			System.out.printf("%-30s","멤버 상태");
			System.out.println();
			
			for(DMembershipDTO membership : memberships) {

				System.out.printf("%-30s",membership.getMembershipId());
				System.out.print("|");
				System.out.printf("%-30s",membership.getJoinedAt());
				System.out.print("|");
				System.out.printf("%-30s",membership.getMemberRole());
				System.out.print("|");
				System.out.printf("%-30s",membership.getMemberStatus());
				System.out.println();
				
				
			}
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			System.out.println("오류 : " + e.getMessage());
		}
	
		
		
		
		return true;

	}

	
}
