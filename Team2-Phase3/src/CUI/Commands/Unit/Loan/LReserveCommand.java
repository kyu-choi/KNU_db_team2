package CUI.Commands.Unit.Loan;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.DateReader;
import CUI.Tool.MultipleReader;
import Team2.DTO.DResourceDTO;

public class LReserveCommand extends CommandBase {

	public LReserveCommand(Scanner sc) {
		super(2, "자원 예약", sc);

	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
	

		System.out.println("현재 유닛에 등록된 자원 정보");
		try {
			List<DResourceDTO> resources = this.getAppContainer().getResourceService().listResources(this.getFormMemory().getSelectedManagementUnitID());

			System.out.printf("%-30s","자원 ID");
			System.out.print("|");
			System.out.printf("%-30s","자원 이름");
			System.out.print("|");
			System.out.printf("%-30s","자원 종류");
			System.out.print("|");
			System.out.printf("%-30s","위치");
			System.out.print("|");
			System.out.printf("%-30s","상태");

			System.out.println();
			for(DResourceDTO resource : resources) {

				System.out.printf("%-30s",resource.getResourceId());
				System.out.print("|");
				System.out.printf("%-30s",resource.getName());
				System.out.print("|");
				System.out.printf("%-30s",resource.getResourceType());
				System.out.print("|");
				System.out.printf("%-30s",resource.getLocation());
				System.out.print("|");
				System.out.printf("%-30s",resource.getResourceStatus());
				System.out.println();
				
			}
		} catch (Exception e) {
			System.out.println("오류 : " +e.getMessage());
		}

		String[] answers = new MultipleReader(scanner, new String[] {
				"위 자원 정보를 확인하고 예약할 자원 고유 번호를 입력하십시오.",
			}).run();
		LocalDateTime startAt = new DateReader(scanner, "예약 시작 날짜를 입력하십시오.").run();
		
		LocalDateTime endAt = new DateReader(scanner, "예약 종료 날짜를 입력하십시오.").run();
		
			
		
		try {
			long result =this.getAppContainer().getReservationService().createReservation(getFormMemory().getUserID(), getFormMemory().getSelectedMembershipId(),  Long.parseLong(answers[0]),
					startAt, endAt
					);
			
			
			System.out.println("예약이 완료 되었습니다. 예약 번호 : " + result);
		
			
		} catch (IllegalArgumentException | SecurityException e) {
			System.out.println("[오류] " + e.getMessage());
		} catch (IllegalStateException e) {
			if ("예약 작업은 자동 커밋을 끈 트랜잭션에서 실행해야 합니다.".equals(e.getMessage())) {
				e.printStackTrace();
				System.out.println("오류 : " + e.getMessage());
			} else {
				System.out.println("[오류] " + e.getMessage());
			}
		} catch (SQLException | InterruptedException e) {
			e.printStackTrace();
			System.out.println("오류 : " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("오류 : " + e.getMessage());
		}
		
		
		
		return true;

	}

}
