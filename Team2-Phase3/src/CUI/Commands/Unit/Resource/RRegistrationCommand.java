package CUI.Commands.Unit.Resource;

import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;

public class RRegistrationCommand extends CommandBase{

	public RRegistrationCommand(Scanner sc) {
		super(1,"*관리자용* 자원 등록",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();

		try {
			boolean isAdmin = getAppContainer().getMembershipService().isAdminByUserId(
					getFormMemory().getUserID(),
					getFormMemory().getSelectedManagementUnitID());
			if (!isAdmin) {
				System.out.println("[오류] 관리자 권한이 필요합니다.");
				return true;
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("[시스템 오류] 관리자 권한 확인 중 오류가 발생했습니다.");
			return true;
		}

		System.out.println("현재 관리 유닛 " + this.getFormMemory().getSelectedManagementUnitID() +"에 새 자원을 등록합니다.");
		String[] answers = new MultipleReader(scanner, new String[] {
			"이 자원의 이름을 입력하십시오.",
			"이 자원의 위치를 입력하십시오.",
			"이 자원의 설명을 입력하십시오."
		}).run();

		String resourceType;
		while (true) {
			System.out.println("자원 종류를 선택하십시오.");
			System.out.println("[1번] 공간 (SPACE)");
			System.out.println("[2번] 장비 (EQUIPMENT)");
			System.out.println("[-1번] 등록 취소");
			System.out.print("입력 > ");
			String input = scanner.nextLine().trim();

			if ("-1".equals(input)) {
				return true;
			} else if ("1".equals(input)) {
				resourceType = "SPACE";
				break;
			} else if ("2".equals(input)) {
				resourceType = "EQUIPMENT";
				break;
			}
			System.out.println("[오류] 1, 2 또는 -1을 입력해 주세요.");
		}
		
		try {
			this.getAppContainer().getResourceService().addResource(
					this.getFormMemory().getUserID(), 
					this.getFormMemory().getSelectedManagementUnitID(),
					answers[1],
					answers[0],
					answers[2],
					resourceType);
		}catch(Exception e) {
			System.out.println("오류 : " + e.getMessage());
		}
		return true;

	}

	
}
