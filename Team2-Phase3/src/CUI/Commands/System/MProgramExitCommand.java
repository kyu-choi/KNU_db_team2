package CUI.Commands.System;

import java.util.Scanner;

import CUI.Commands.CommandBase;


public class MProgramExitCommand extends CommandBase{

	public MProgramExitCommand(Scanner sc) {
		super(10, "프로그램 종료",sc);
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println("프로그램을 종료합니다.");
		System.exit(0);
		
		return true;
		
	}

	
}
