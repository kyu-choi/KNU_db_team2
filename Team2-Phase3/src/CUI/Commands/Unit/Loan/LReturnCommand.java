package CUI.Commands.Unit.Loan;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.DateReader;
import CUI.Tool.MultipleReader;

public class LReturnCommand extends CommandBase{

	public LReturnCommand(Scanner sc) {
		super(5,"반납하기",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();

		String[] answers = new MultipleReader(scanner, new String[] {
				"반납할 대여 고유 번호를 입력하십시오.",
				"반납 시 메시지 사항을 입력하십시오."
			}).run();
		
		try {
			long result =this.getAppContainer().getLoanService().returnLoan(getFormMemory().getUserID(), Long.parseLong(answers[0]),answers[1] );
			

			if(result>0) {
				System.out.println("반납 처리 완료 되었습니다.");
			}else {
				System.out.println("반납 할 사항이 없습니다.");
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
