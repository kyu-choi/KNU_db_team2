package CUI.Commands.Unit.Penalty;

import java.util.Scanner;

import CUI.Commands.CommandBase;

public class PAddPointCommand extends CommandBase{

	public PAddPointCommand(Scanner sc) {
		super(3,"*관리자용* 벌점 부여",sc);
		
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

		long destMembershipId = readLong("벌점을 부여할 대상 Membership ID를 입력하세요.");
		Long loanId = readOptionalLong("벌점과 관련된 Loan ID를 입력하세요. 없는 경우 비워둘 수 있습니다.");
		long pointDelta = readLong("부여할 벌점을 정수로 입력하세요.");
		System.out.println("사유를 입력하십시오.");
		System.out.print("입력 > ");
		String reason = scanner.nextLine();

		try {
			long penaltyPoint = this.getAppContainer().getPenaltyService().addPenaltyPoint(pointDelta, reason, destMembershipId, this.getFormMemory().getUserID(),loanId);
			System.out.println("멤버십 " + destMembershipId + "에 벌점 " + pointDelta +"점을 부여해서 새 패널티 기록 " +penaltyPoint +"가 등록되었습니다.");
		} catch(Exception e) {
			if (e.getMessage() != null && !e.getMessage().startsWith("Internal Server Error")) {
				System.out.println("[오류] " + e.getMessage());
			} else {
				e.printStackTrace();
				System.out.println("[시스템 오류] 벌점 부여 중 오류가 발생했습니다.");
			}
		}
		
		
		
		return true;

	}

	private long readLong(String message) {
		while (true) {
			System.out.println(message);
			System.out.print("입력 > ");
			String input = scanner.nextLine().trim();
			try {
				return Long.parseLong(input);
			} catch (NumberFormatException e) {
				System.out.println("[오류] 정수를 입력해 주세요.");
			}
		}
	}

	private Long readOptionalLong(String message) {
		while (true) {
			System.out.println(message);
			System.out.print("입력 > ");
			String input = scanner.nextLine().trim();
			if (input.isEmpty()) {
				return null;
			}
			try {
				return Long.parseLong(input);
			} catch (NumberFormatException e) {
				System.out.println("[오류] 정수 또는 빈 값을 입력해 주세요.");
			}
		}
	}

	
}
