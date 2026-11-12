package CUI.Commands;

import java.util.Scanner;

import CUI.SystemMemory.AppContainer;
import CUI.SystemMemory.FormMemory;

/***
 * CommandBase
 * 대주제 명령어 하나를 관리할 수 있도록 돕는 추상 클래스입니다.
 * 해당 클래스를 상속해서 실제 명령어 하나를 구현하고 CommandSelector에서 등록하여 손 쉽게 사용할 수 있습니다.
 */
public abstract class CommandBase {

	
	//현재 CUI에서 연결된 앱 컨테이너
	protected AppContainer appContainer;
	
	//사용자의 현재 로그인 된 아이디 또는 임시 정보 (폼 화면)에서 표시되는 그룹의 아이디 등이 보관되는 메모리
	protected FormMemory formMemory;
	
	private int num = 0;
	private String help="명령어 설명";
	protected Scanner scanner;
	
	public Scanner getScanner() {
		return scanner;
	}
	public CommandBase(int num, String help,Scanner scanner) {
		this.num=num;
		this.help=help;
		this.scanner=scanner;
		
		this.appContainer = AppContainer.getInstance();
		this.formMemory=this.appContainer.getFormMemory();
	}
	
	/**
	 * 이 명령어가 표시될 것인지에 대한 콜백 함수입니다.
	 */
	public boolean isShow() {
		return true;
	}
	public abstract boolean execute();
	
	public String getHelpMessage() {
		return help;
	}
	public int getCommandNum() {
		return num;
	}
	protected AppContainer getAppContainer() {
		return this.appContainer;
	}
	protected FormMemory getFormMemory() {
		return this.formMemory;
		
	}
}
