package CUI.Commands.Unit.Loan;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.Tool.DateReader;
import CUI.Tool.MultipleReader;
import Team2.DTO.DLoanDTO;
import Team2.DTO.DPenaltyDTO;
import Team2.DTO.DReservationDTO;

public class MyStatusCommand extends CommandBase {

	public MyStatusCommand(Scanner sc) {
		super(7, "내 예약 및 대여 현황", sc);

	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub
		
		System.out.println();
		
	
		
		try {
			System.out.println("");
			System.out.println("-------------- 내 예약 현황 --------------");
			
			List<DReservationDTO> result =this.getAppContainer().getReservationService().listReservationsByUserId(this.formMemory.getUserID(), this.formMemory.getSelectedManagementUnitID());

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

			System.out.println("");
			System.out.println("-------------- 내 대여 현황 --------------");
			
			List<DLoanDTO> result2 =this.getAppContainer().getLoanService().listLoanByUserId(this.formMemory.getUserID(), this.formMemory.getSelectedManagementUnitID());

			System.out.printf("%-30s","대여 고유 번호");
			
			System.out.print("|");
			System.out.printf("%-30s","예약 고유 번호");
			System.out.print("|");
			System.out.printf("%-30s","사용 시작");
			System.out.print("|");
			System.out.printf("%-30s","사용 종료");
			System.out.print("|");
			System.out.printf("%-30s","반납 시점");
			System.out.print("|");
			System.out.printf("%-30s","반납 상태");
			System.out.print("|");
			System.out.printf("%-30s","설명");
			System.out.println();				

			for(DLoanDTO reservation : result2) {

				System.out.printf("%-30s",reservation.getLoanId());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getReservationId());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getUsageStartedAt());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getDueAt());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getReturnedAt());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getReturnStatus());
				System.out.print("|");
				System.out.printf("%-30s",reservation.getReturnDescription());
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
