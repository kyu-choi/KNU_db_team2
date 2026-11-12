package CUI.Commands.Account;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.MultipleReader;
import Team2.DTO.DUserDTO;

public class LoginCommand extends CommandBase{

	public LoginCommand(Scanner sc) {
		super(2, "로그인 하기",sc);
	}

	@Override
	public boolean execute() {
		System.out.println();
		System.out.println("서비스 로그인을 진행합니다.");
		boolean firstAttempt = true;

		while (true) {
			String prompt = firstAttempt
					? "로그인할 사용자 고유 번호를 입력하십시오."
					: "로그인할 사용자 고유 아이디를 다시 입력하십시오.";
			String input = new MultipleReader(scanner, new String[] { prompt }).run()[0].trim();
			firstAttempt = false;

			if (input.isEmpty()) {
				System.out.println("유효한 사용자 고유 아이디를 입력해야 합니다.");
				continue;
			}

			long requestedUserId;
			try {
				requestedUserId = Long.parseLong(input);
			} catch (NumberFormatException e) {
				System.out.println("사용자 고유 아이디는 숫자로 입력해야 합니다.");
				continue;
			}

			if (requestedUserId == 0) {
				System.out.println("로그인을 취소합니다.");
				return true;
			}
			if (requestedUserId < 0) {
				System.out.println("사용자 고유 아이디는 양수로 입력해야 합니다.");
				continue;
			}

			try {
				Optional<DUserDTO> user = this.getAppContainer().getUserService()
						.findLoginUser(requestedUserId);
				if (user.isEmpty()) {
					System.out.println("존재하지 않는 사용자 고유 아이디입니다.");
					continue;
				}

				DUserDTO loginUser = user.get();
				getFormMemory().setLoginUser(loginUser.getUserId(), loginUser.getName());
				System.out.println(loginUser.getName() + " 계정으로 로그인되었습니다!");
				return false;
			} catch (IllegalStateException e) {
				System.out.println(e.getMessage());
			} catch (SQLException e) {
				System.out.println("데이터베이스 오류로 로그인을 중단합니다: " + e.getMessage());
				return true;
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				System.out.println("로그인 처리가 중단되었습니다: " + e.getMessage());
				return true;
			} catch (Exception e) {
				System.out.println("예상하지 못한 오류로 로그인을 중단합니다 ("
						+ e.getClass().getSimpleName() + "): " + e.getMessage());
				return true;
			}
		}
		
	}

}
