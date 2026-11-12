package CUI.Commands.Unit.Loan;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.DateReader;
import CUI.Tool.MultipleReader;

public class LStartLoanCommand extends CommandBase{

	public LStartLoanCommand(Scanner sc) {
		super(4,"대여시작 하기",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();

		new MyStatusCommand(scanner).execute();
		
		String[] answers = new MultipleReader(scanner, new String[] {
				"대여를 실제 수행할 예약 번호를 입력하십시오."
			}).run();

		LocalDateTime endAt = new DateReader(scanner, "실제 대여 종료 날짜를 입력하십시오.").run();
		try {
			long result =this.getAppContainer().getLoanService().createLoan(this.formMemory.getUserID(), Long.parseLong(answers[0]), endAt);

			if(result>0) {
				System.out.println("대여 처리 완료 되었습니다.");
			}else {
				System.out.println("대여 할 사항이 없습니다.");
			}
		
		} catch (IllegalArgumentException | SecurityException e) {
			System.out.println("[오류] " + e.getMessage());
		} catch (IllegalStateException e) {
			if ("대여 작업은 자동 커밋을 끈 트랜잭션에서 실행해야 합니다.".equals(e.getMessage())) {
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
