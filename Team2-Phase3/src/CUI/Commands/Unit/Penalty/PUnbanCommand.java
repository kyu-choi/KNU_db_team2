package CUI.Commands.Unit.Penalty;

import java.util.Scanner;

import CUI.Commands.CommandBase;

public class PUnbanCommand extends CommandBase{

	public PUnbanCommand(Scanner sc) {
		super(5,"*관리자용* 멤버 이용 제한 해제",sc);
		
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

		long destMembershipId = readMembershipId();
		try {
			int rows = this.getAppContainer().getRestrictionService().deleteRestriction(destMembershipId, this.formMemory.getUserID());
			
			if(rows>0) {
				System.out.println("해당 제한이 제거되었습니다.");
			}else {
				System.out.println("해당 사용자는 이미 제한되어 있지 않습니다.");
			}
		} catch (Exception e) {
			if (e.getMessage() != null && !e.getMessage().startsWith("Internal Server Error")) {
				System.out.println("[오류] " + e.getMessage());
			} else {
				e.printStackTrace();
				System.out.println("[시스템 오류] 이용 제한 해제 중 오류가 발생했습니다.");
			}
		}
		
		
		return true;

	}

	private long readMembershipId() {
		while (true) {
			System.out.println("제한을 해제할 대상 Membership ID를 입력하세요.");
			System.out.print("입력 > ");
			String input = scanner.nextLine().trim();
			try {
				return Long.parseLong(input);
			} catch (NumberFormatException e) {
				System.out.println("[오류] Membership ID는 정수로 입력해 주세요.");
			}
		}
	}

	
}
