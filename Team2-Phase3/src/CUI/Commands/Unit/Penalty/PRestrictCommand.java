package CUI.Commands.Unit.Penalty;

import java.time.LocalDateTime;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.DateReader;

public class PRestrictCommand extends CommandBase{

	public PRestrictCommand(Scanner sc) {
		super(4,"*관리자용* 멤버 이용 제한 설정",sc);
		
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
		System.out.println("제한 사유를 입력하십시오.");
		System.out.print("입력 > ");
		String reason = scanner.nextLine();
		LocalDateTime timestamp = new DateReader(scanner, "제한이 해제될 날짜를 입력합니다.").run();

		try {
			long idx = this.getAppContainer().getRestrictionService().addRestriction(timestamp, reason,destMembershipId, this.getFormMemory().getUserID());
			System.out.println("새 제한(" + idx +")이 등록되었습니다.");
		} catch (Exception e) {
			if (e.getMessage() != null && !e.getMessage().startsWith("Internal Server Error")) {
				System.out.println("[오류] " + e.getMessage());
			} else {
				e.printStackTrace();
				System.out.println("[시스템 오류] 이용 제한 설정 중 오류가 발생했습니다.");
			}
		}
		
		
		return true;

	}

	private long readMembershipId() {
		while (true) {
			System.out.println("제한을 적용할 대상 Membership ID를 입력하세요.");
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
