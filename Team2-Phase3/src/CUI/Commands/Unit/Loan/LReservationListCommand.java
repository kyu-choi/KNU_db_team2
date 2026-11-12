package CUI.Commands.Unit.Loan;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Commands.Unit.Resource.ResourceCommand;
import CUI.Tool.DateReader;
import CUI.Tool.MultipleReader;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DReservationDTO;
import Team2.DTO.DResourceDTO;

public class LReservationListCommand extends CommandBase {

	public LReservationListCommand(Scanner sc) {
		super(1, "자원 예약 현황", sc);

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
				"예약 상황을 조회할 자원 번호를 입력하십시오.",
			}).run();
		
		try {
			System.out.println("");
			
			List<DReservationDTO> result =this.getAppContainer().getReservationService().listReservationsByResourceId(Long.parseLong(answers[0]));
			

			System.out.printf("%-30s","예약 고유 번호");
			System.out.print("|");
			System.out.printf("%-30s","자원 고유 번호");
			System.out.print("|");
			
			System.out.printf("%-30s","예약자 멤버 번호");
			System.out.print("|");
			System.out.printf("%-30s","시작 일자");
			System.out.print("|");
			System.out.printf("%-30s","종료 일자");
			System.out.print("|");
			System.out.printf("%-30s","예약 상태");

			System.out.println();
			
			for(DReservationDTO reservation : result) {

				System.out.printf("%-30s",reservation.getReservationId());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getResourceId());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getMembershipId());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getStartAt());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getEndAt());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getReservationStatus());
				System.out.println();				
			}
		
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			System.out.println("오류 : " + e.getMessage());
		}
		
		
		
		return true;

	}

}
