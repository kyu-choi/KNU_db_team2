package CUI.Commands.Unit.Announce;

import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;

public class AWriteCommand extends CommandBase{

	public AWriteCommand(Scanner sc) {
		super(2,"*관리자용* 공지 작성",sc);
		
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

		String[] answers = new MultipleReader(scanner, new String[] {
			"공지 사항 제목을 입력하십시오.",
			"공지 사항 내용을 입력하십시오."
		}).run();
		
		
		
		try {
			long index = getAppContainer().getNoticeService().addNotice(answers[0],answers[1], getFormMemory().getUserID(),getFormMemory().getSelectedManagementUnitID());
			System.out.println("새 게시글을 작성했습니다. 게시글 인덱스 : " + index);
			
		} catch (Exception e) {
			System.out.println("오류 : " + e.getMessage());
		}
		
	
		
		
		return true;

	}

	
}
