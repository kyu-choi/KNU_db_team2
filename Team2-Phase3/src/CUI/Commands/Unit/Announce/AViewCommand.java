package CUI.Commands.Unit.Announce;

import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;
import Team2.DTO.DNoticeDTO;
import Team2.DTO.DUnitDTO;

public class AViewCommand extends CommandBase{

	public AViewCommand(Scanner sc) {
		super(1,"공지 게시글 목록 보기",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
		System.out.println("현재 이 유닛의 공지 사항 목록입니다.");

		try {
			List<DNoticeDTO> notices= getAppContainer().getNoticeService().listNotice(getFormMemory().getUserID(), getFormMemory().getSelectedManagementUnitID());

			System.out.printf("%-30s","번호");
			System.out.print("|");
			System.out.printf("%-30s","날짜");
			System.out.print("|");
			System.out.printf("%-30s","제목");
			System.out.print("|");
			System.out.printf("%-30s","내용");
			System.out.println();
			
			for(DNoticeDTO notice : notices) {
				System.out.printf("%-30s",notice.getNoticeId());
				System.out.print("|");
				System.out.printf("%-30s",notice.getCreatedAt());
				System.out.print("|");
				System.out.printf("%-30s",notice.getTitle());
				System.out.print("|");
				System.out.printf("%-30s",notice.getContent());
				System.out.println();
			}
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			System.out.println("내부 시스템 오류 입니다. " + e.getMessage());
		}
		
		
	
		
		
		
		return true;

	}

	
}
