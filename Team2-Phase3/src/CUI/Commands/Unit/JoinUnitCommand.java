package CUI.Commands.Unit;

import java.sql.SQLException;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;

public class JoinUnitCommand extends CommandBase{

	public JoinUnitCommand(Scanner sc) {
		super(4,"관리 유닛 참여하기",sc);
		
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
		String[] answers = new MultipleReader(scanner, new String[] {
			"가입할 유닛 번호를 입력하세요.",
			"유닛 관리자에게 받은 초대 코드를 입력하세요.",
		}).run();

		try {
			long result= getAppContainer().getMembershipService().joinUnit(getFormMemory().getUserID(), Long.parseLong(answers[0]), answers[1]);

			System.out.println("유닛에 성공적으로 가입되었습니다. 멤버십 번호 : " + result);
			
			
		} catch (NumberFormatException e) {
			System.out.println("[오류] 올바른 관리 유닛 번호를 입력해 주세요.");
		} catch (IllegalStateException | IllegalArgumentException | SecurityException e) {
			System.out.println("[오류] " + e.getMessage());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			e.printStackTrace();
			System.out.println("[시스템 오류] 관리 유닛 참여 처리가 중단되었습니다.");
		} catch (SQLException e) {
			e.printStackTrace();
			System.out.println("[시스템 오류] 데이터베이스 처리 중 오류가 발생했습니다.");
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("[시스템 오류] 관리 유닛 참여 중 오류가 발생했습니다.");
		}
		
		
		
		return true;
		

	}

	
}
