package CUI.Tool;

import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;


/***
 * MultipleReader
 * 이 클래는 Scanner로 부터 복수개의 질문을 차례로 받을 때 리스트 단위로 바로 건네 받을 수 있도록 돕습니다.
 * 
 * 예시)
 * new MultipleReader(sc instance, new String[]{"이름은 무엇입니까?", 나이는 몇 살입니까?"}) -> String[] 결과
 */
public class MultipleReader{

	String[] messages;
	Scanner sc;
	public MultipleReader(Scanner sc,String[] messages) {
		this.messages=messages;
		this.sc=sc;
	}
	
	public String[] run() {
		
		String[] answer = new String[messages.length];
		int idx=0;
		for(String message : messages) {
			System.out.println(message);

			System.out.print("입력 > " );
			answer[idx] = sc.nextLine();
			idx++;
		}
		
		
		return answer;
	}
	
}
