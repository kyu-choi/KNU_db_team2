package CUI.Tool;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Scanner;

public class DateReader {

	String message;
	Scanner sc;
	public DateReader(Scanner sc,String message) {
		this.message=message;
		this.sc=sc;
	}

	public LocalDateTime run() throws NumberFormatException {
		System.out.println("");
		System.out.println(message);

		LocalDate date;
		while (true) {
			System.out.println("연/월/일을 입력하십시오. 형식) yyyy-mm-dd | yyyy/mm/dd | yyyy mm dd  | yyyy.mm.dd");
			System.out.print("입력 >");
			String ymd = sc.nextLine().trim();

			try {
				String[] dateParts = ymd.split("[-/.\\s]+");
				if (dateParts.length != 3) {
					throw new NumberFormatException();
				}
				date = LocalDate.of(
						Integer.parseInt(dateParts[0]),
						Integer.parseInt(dateParts[1]),
						Integer.parseInt(dateParts[2]));
				break;
			} catch (DateTimeException | NumberFormatException e) {
				System.out.println("[오류] 올바른 날짜를 입력해 주세요.");
			}
		}

		LocalTime time;
		while (true) {
			System.out.println("시/분/초를 입력하십시오. 형식) hh-mm-ss | hh/mm/ss | hh mm ss | hh.mm.ss");
			System.out.print("입력 >");
			String hms = sc.nextLine().trim();

			try {
				if (hms.isEmpty()) {
					time = LocalTime.MIDNIGHT;
				} else {
					String[] timeParts = hms.split("[-/.\\s]+");
					if (timeParts.length != 3) {
						throw new NumberFormatException();
					}
					time = LocalTime.of(
							Integer.parseInt(timeParts[0]),
							Integer.parseInt(timeParts[1]),
							Integer.parseInt(timeParts[2]));
				}
				break;
			} catch (DateTimeException | NumberFormatException e) {
				System.out.println("[오류] 올바른 시간을 입력해 주세요.");
			}
		}

		return LocalDateTime.of(date, time);
	}
}
