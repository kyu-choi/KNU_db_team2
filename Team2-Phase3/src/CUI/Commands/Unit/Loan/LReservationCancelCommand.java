package CUI.Commands.Unit.Loan;

import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;
import Team2.DTO.DMembershipDTO;

public class LReservationCancelCommand extends CommandBase{

	public LReservationCancelCommand(Scanner sc) {
		super(3,"예약 취소하기",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
	
		String[] answers = new MultipleReader(scanner, new String[] {
				"예약을 취소할 예약 번호를 입력하십시오.",
			}).run();
			
		
		try {
			int reserved =this.getAppContainer().getReservationService().cancelReservation(this.getFormMemory().getUserID(), Long.parseLong(answers[0]));
			
			if(reserved>0) {
				System.out.println("예약이 취소되었습니다.");
			}else {
				System.out.println("예약을 취소할 사항이 없습니다.");
			}
			
		} catch (IllegalArgumentException | SecurityException e) {
			System.out.println("[오류] " + e.getMessage());
		} catch (IllegalStateException e) {
			if ("예약 작업은 자동 커밋을 끈 트랜잭션에서 실행해야 합니다.".equals(e.getMessage())) {
				e.printStackTrace();
				System.out.println("오류 : " + e.getMessage());
			} else {
				System.out.println("[오류] " + e.getMessage());
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("오류 : " + e.getMessage());
		}
		
		
		return true;

	}

	
}
