package CUI.Commands;

import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.Scanner;

import CUI.SystemMemory.AppContainer;
import CUI.SystemMemory.FormMemory;

public class CommandSelector {

	Boolean enableBack = true;
	
	HashMap<Integer, CommandBase> commands =new HashMap<Integer,CommandBase>();
	Scanner sc;
	FormMemory formMemory;
	public CommandSelector(Scanner sc) {
		this.sc=sc;
		this.formMemory=AppContainer.getInstance().getFormMemory();
	}
	public void addCommandListener(CommandBase command) throws Exception {
		if(commands.containsKey(command.getCommandNum())){
			throw new Exception("이미 다른 명령어에서 사용 중인 명령어 번호입니다.");
		}
	
		commands.put(command.getCommandNum(), command);
	}
	
	public void setEnableBack(boolean enableBack) {
		this.enableBack=enableBack;
		
	}
	
	
	public boolean run() {
		/**
		 * 매 명령 입력마다 시스템에 등록된 모든 명령어의 도움말을 표시합니다.
		 */
		if(this.enableBack) {
			System.out.println("[0번] 뒤로가기");
		}
		for(int commandNum : commands.keySet()) {
			CommandBase command = commands.get(commandNum);
			if(command.isShow())
				System.out.println("[" + commandNum+"번] "+ command.getHelpMessage());
			
		}
		
		System.out.print("[" + formMemory.getLoginUserDisplay() + "] 번호 입력 > ");
		if (!sc.hasNextLine()) {
			throw new NoSuchElementException("표준 입력이 종료되었습니다.");
		}
		String number = sc.nextLine().trim();
		if (number.isEmpty()) {
			System.out.println("[오류] 메뉴 번호를 입력해 주세요.");
			System.out.println("");
			return true;
		}

		int num;
		try {
			num = Integer.parseInt(number);
		}catch(NumberFormatException ea) {
			System.out.println("[오류] 올바른 메뉴 번호를 입력해 주세요.");
			System.out.println("");
			return true;
		}

		if(this.enableBack)
			if(num==0)
				return false;
		if(commands.containsKey(num) && commands.get(num).isShow()) {
		
			CommandBase command = commands.get(num);

			
			if(command.execute()) {
				//이 요청에서 false가 반환되면 현재 Selector을 벗어나라는 내부적인 의미로 사용합니
			}else
				return false;
			
		}else {
			System.out.println("[오류] 존재하지 않는 메뉴 번호입니다.");
		}
		System.out.println("");
		return true;
		
		
	}
}
