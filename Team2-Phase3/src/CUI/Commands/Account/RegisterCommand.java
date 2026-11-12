package CUI.Commands.Account;

import java.sql.SQLException;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;


public class RegisterCommand extends CommandBase{

	public RegisterCommand(Scanner sc) {
		super(1, "회원가입 하기",sc);
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub

		System.out.println();
		System.out.println("서비스 회원가입을 진행합니다.");
		String[] answers = new MultipleReader(scanner, new String[] {
			"새로 가입할 이름을 입력하세요.",
		}).run();
		
		try {
			long userId = this.getAppContainer().getUserService().registerUser(answers[0]);
			System.out.println("사용자 가입이 완료되었습니다. 사용자 고유 아이디 : " + userId);
			System.out.println("내부 고유 번호로 자동 로그인 합니다.");
			this.getFormMemory().setLoginUser(userId, answers[0].trim());
			
		} catch (Exception e) {
			System.out.println("오류 : " + e.getMessage());
		}
		
		
		return true;
		
	}

}
