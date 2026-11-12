package CUI.Commands.Unit.Announce;

import java.util.Scanner;

import CUI.Commands.CommandBase;

public class ADeleteCommand extends CommandBase{

	public ADeleteCommand(Scanner sc) {
		super(3,"*관리자용* 공지 삭제",sc);
		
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

		long noticeId;
		while (true) {
			System.out.println("삭제할 공지 사항 인덱스를 입력하십시오. (-1: 취소)");
			System.out.print("입력 > ");
			String input = scanner.nextLine().trim();

			try {
				noticeId = Long.parseLong(input);
			} catch (NumberFormatException e) {
				System.out.println("[오류] 1 이상의 공지 ID를 입력하거나 -1을 입력해 취소하세요.");
				continue;
			}

			if (noticeId == -1) {
				return true;
			}
			if (noticeId > 0) {
				break;
			}
			System.out.println("[오류] 1 이상의 공지 ID를 입력하거나 -1을 입력해 취소하세요.");
		}

		try {
			boolean result = getAppContainer().getNoticeService().deleteNotice( getFormMemory().getUserID(), noticeId);
			
			if(result)
				System.out.println("공지 사항을 제거했습니다.");
			else
				System.out.println("[오류] 해당 공지가 존재하지 않거나 현재 유닛에 속하지 않습니다.");
		} catch (Exception e) {
			if ("그런 공지 사항 게시글은 존재하지 않습니다.".equals(e.getMessage())
					|| "이 유닛의 관리자만 게시글을 제거할 수 있습니다.".equals(e.getMessage())) {
				System.out.println("[오류] 해당 공지가 존재하지 않거나 현재 유닛에 속하지 않습니다.");
			} else {
				e.printStackTrace();
				System.out.println("[시스템 오류] 공지 삭제 중 오류가 발생했습니다.");
			}
		}
		
		
		
		return true;

	}

	
}
