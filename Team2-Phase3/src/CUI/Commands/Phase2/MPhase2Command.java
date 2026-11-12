package CUI.Commands.Phase2;

import java.sql.Timestamp;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import CUI.Commands.CommandBase;
import CUI.SystemMemory.AppContainer;
import CUI.Tool.MultipleReader;
import Team2.DTO.DPenaltyDTO;
import Team2.Phase2.PhaseRepository;
import Team2.Phase2.PhaseService;
import Team2.Phase2.DTO.PhaseQuery10DTO;
import Team2.Phase2.DTO.PhaseQuery11DTO;
import Team2.Phase2.DTO.PhaseQuery1DTO;
import Team2.Phase2.DTO.PhaseQuery2DTO;
import Team2.Phase2.DTO.PhaseQuery3DTO;
import Team2.Phase2.DTO.PhaseQuery4DTO;
import Team2.Phase2.DTO.PhaseQuery5DTO;
import Team2.Phase2.DTO.PhaseQuery6DTO;
import Team2.Phase2.DTO.PhaseQuery7DTO;
import Team2.Phase2.DTO.PhaseQuery8DTO;
import Team2.Phase2.DTO.PhaseQuery9DTO;
public class MPhase2Command extends CommandBase {

	public MPhase2Command(Scanner sc) {
		super(9, "Phase2 11개 명령어", sc);
	}

	@Override
	public boolean execute() {
		// TODO Auto-generated method stub

		while (true) {
			try {

				PhaseService ps = AppContainer.getInstance().getPhaseService();
				
				System.out.println();
				System.out.println("---------- Phase 2 SQL 조회 메뉴 ----------");
				System.out.println();
				System.out.println("[0번] 이전 메뉴로 돌아가기");
				System.out.println("[1번] 사용 가능한 자원 조회 (유닛·자원 종류별 검색)");
				System.out.println("[2번] 특정 유닛의 자원 및 유닛 생성자 조회");
				System.out.println("[3번] 관리 유닛별 전체 예약 건수 조회");
				System.out.println("[4번] 회원 수가 가장 많은 관리 유닛 조회");
				System.out.println("[5번] 예약 이력이 있는 멤버십 조회 (취소 포함)");
				System.out.println("[6번] 생성자 상태별 관리 유닛 조회 (기본: ACTIVE)");
				System.out.println("[7번] 최소 예약 횟수 이상인 자원 조회 (취소 포함)");
				System.out.println("[8번] 전체 대여 이력 조회 (대여 시작 시각순)");
				System.out.println("[9번] 관리 유닛별 대여 건수 조회 (반납 상태별)");
				System.out.println("[10번] 예약 이력은 있지만 대여 이력이 없는 사용자 조회 (예약 요청 기준일 적용)");
				System.out.println("[11번] 특정 멤버십의 벌점 이력 조회");
				System.out.println();
				System.out.print("[" + getFormMemory().getLoginUserDisplay()
						+ "] 실행할 메뉴 번호를 입력하세요 > ");

				String idx = scanner.nextLine();
				String[] answers;

				if (idx.equals("0")) {
					break;
				}else if (idx.equals("1")) {
					Long unitId = null;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("조회할 유닛 ID를 입력하세요. (0: 전체, -1: 취소)");
						System.out.print("입력 > ");
						String unitIdInput = scanner.nextLine().trim();

						long parsedUnitId;
						try {
							parsedUnitId = Long.parseLong(unitIdInput);
						} catch (NumberFormatException e) {
							System.out.println("유닛 ID는 숫자로 입력해야 합니다.");
							continue;
						}

						if (parsedUnitId == -1) {
							queryCancelled = true;
							break;
						}
						if (parsedUnitId < 0) {
							System.out.println("유닛 ID는 0 또는 양수로 입력해야 합니다.");
							continue;
						}

						unitId = parsedUnitId == 0 ? null : parsedUnitId;
						break;
					}

					if (queryCancelled) {
						continue;
					}

					String resourceType = null;
					while (true) {
						System.out.println("자원 종류를 선택하세요. (-1: 취소)");
						System.out.println("[0번] 전체");
						System.out.println("[1번] 공간 (SPACE)");
						System.out.println("[2번] 장비 (EQUIPMENT)");
						System.out.print("입력 > ");
						String resourceTypeInput = scanner.nextLine().trim();

						int resourceTypeNumber;
						try {
							resourceTypeNumber = Integer.parseInt(resourceTypeInput);
						} catch (NumberFormatException e) {
							System.out.println("자원 종류는 숫자로 입력해야 합니다.");
							continue;
						}

						if (resourceTypeNumber == -1) {
							queryCancelled = true;
							break;
						}
						if (resourceTypeNumber == 0) {
							resourceType = null;
							break;
						}
						if (resourceTypeNumber == 1) {
							resourceType = "SPACE";
							break;
						}
						if (resourceTypeNumber == 2) {
							resourceType = "EQUIPMENT";
							break;
						}

						System.out.println("자원 종류는 0, 1, 2 중에서 선택해야 합니다.");
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery1DTO> result = ps.getQuery1AvailableResources(unitId, resourceType);

					System.out.printf("%-30s","ResourceID");
					System.out.print("|");
					System.out.printf("%-30s","ResourceType");
					System.out.print("|");
					System.out.printf("%-30s","Name");
					System.out.println();
					for(PhaseQuery1DTO dto : result) {

						System.out.printf("%-30s", dto.getResourceId());
						System.out.print("|");
						System.out.printf("%-30s", dto.getResourceType());
						System.out.print("|");
						System.out.printf("%-30s", dto.getName());
						System.out.println();
						
					}

				} else if (idx.equals("2")) {
					long managementUnitId = 0;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("조회할 관리 유닛 ID를 입력하세요.");
						System.out.println("(1 이상의 정수)");
						System.out.println();
						System.out.println("[-1] 이전 메뉴로 돌아가기");
						System.out.println();
						System.out.print("입력 > ");
						String unitIdInput = scanner.nextLine().trim();

						try {
							managementUnitId = Long.parseLong(unitIdInput);
						} catch (NumberFormatException e) {
							System.out.println("잘못된 입력입니다. 1 이상의 정수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						if (managementUnitId == -1) {
							queryCancelled = true;
							break;
						}
						if (managementUnitId < 1) {
							System.out.println("잘못된 입력입니다. 1 이상의 정수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						break;
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery2DTO> result = ps.getQuery2(managementUnitId);

					System.out.printf("%-30s","CreatorName");
					System.out.print("|");
					System.out.printf("%-30s","ResourceId");
					System.out.print("|");
					System.out.printf("%-30s","ResourceName");
					System.out.println();
					for(PhaseQuery2DTO dto : result) {

						System.out.printf("%-30s", dto.getCreatorName());
						System.out.print("|");
						System.out.printf("%-30s", dto.getResourceId());
						System.out.print("|");
						System.out.printf("%-30s", dto.getResourceName());
						System.out.println();
						
					}
					
				} else if (idx.equals("3")) {
					Long unitId = null;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("조회할 관리 유닛 ID를 입력하세요.");
						System.out.println();
						System.out.println("[0] 전체 관리 유닛 조회");
						System.out.println("[-1] 이전 메뉴로 돌아가기");
						System.out.println();
						System.out.print("입력 > ");
						String unitIdInput = scanner.nextLine().trim();

						long parsedUnitId;
						try {
							parsedUnitId = Long.parseLong(unitIdInput);
						} catch (NumberFormatException e) {
							System.out.println("잘못된 입력입니다. 0 또는 양수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						if (parsedUnitId == -1) {
							queryCancelled = true;
							break;
						}
						if (parsedUnitId < 0) {
							System.out.println("잘못된 입력입니다. 0 또는 양수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						unitId = parsedUnitId == 0 ? null : parsedUnitId;
						break;
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery3DTO> result = ps.getQuery3ReservationCountsByUnit(unitId);
					System.out.printf("%-30s","UnitID");
					System.out.print("|");
					System.out.printf("%-30s","UnitName");
					System.out.print("|");
					System.out.printf("%-30s","예약 개수");
					System.out.println();
					for(PhaseQuery3DTO dto : result) {

						System.out.printf("%-30s", dto.getUnitId());
						System.out.print("|");
						System.out.printf("%-30s", dto.getUnitName());
						System.out.print("|");
						System.out.printf("%-30s", dto.getReservationCount());
						System.out.println();
						
					}

					
				} else if (idx.equals("4")) {
					boolean isAscending = false;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("정렬 방식을 선택하세요.");
						System.out.println("[-1번] 이전 메뉴로 돌아가기");
						System.out.println("[1번] 오름차순 (ASC)");
						System.out.println("[2번] 내림차순 (DESC)");
						System.out.print("입력 > ");
						String sortInput = scanner.nextLine().trim();

						int sortNumber;
						try {
							sortNumber = Integer.parseInt(sortInput);
						} catch (NumberFormatException e) {
							System.out.println("정렬 방식은 숫자로 입력해야 합니다.");
							continue;
						}

						if (sortNumber == -1) {
							queryCancelled = true;
							break;
						}
						if (sortNumber == 1) {
							isAscending = true;
							break;
						}
						if (sortNumber == 2) {
							isAscending = false;
							break;
						}

						System.out.println("정렬 방식은 1 또는 2를 선택해야 합니다.");
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery4DTO> result = ps.getQuery4(isAscending);
					System.out.printf("%-30s","ManagementUnitID");
					System.out.print("|");
					System.out.printf("%-30s","MemberCount");
					System.out.println();
					for(PhaseQuery4DTO dto : result) {
						System.out.printf("%-30s",dto.getManagementUnitId());
						System.out.print("|");
						System.out.printf("%-30s", dto.getMemberCount());
						System.out.println();
					}
					
					
				} else if (idx.equals("5")) {
					Long userId = null;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("---------- 예약 이력이 있는 멤버십 조회 ----------");
						System.out.println();
						System.out.println("조회할 사용자 ID를 입력하세요.");
						System.out.println();
						System.out.println("[0] 전체 사용자 조회");
						System.out.println("[-1] 이전 메뉴로 돌아가기");
						System.out.println();
						System.out.print("입력 > ");
						String userIdInput = scanner.nextLine().trim();

						long parsedUserId;
						try {
							parsedUserId = Long.parseLong(userIdInput);
						} catch (NumberFormatException e) {
							System.out.println("잘못된 입력입니다. 0 또는 양수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						if (parsedUserId == -1) {
							queryCancelled = true;
							break;
						}
						if (parsedUserId < 0) {
							System.out.println("잘못된 입력입니다. 0 또는 양수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						userId = parsedUserId == 0 ? null : parsedUserId;
						break;
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery5DTO> result = ps.getQuery5MembershipsWithReservations(userId);
					System.out.printf("%-30s","UserID");
					System.out.print("|");
					System.out.printf("%-30s","ManagementUnitID");
					System.out.print("|");
					System.out.printf("%-30s","MembershipID");
					System.out.println();
					for(PhaseQuery5DTO dto : result) {
						System.out.printf("%-30s", dto.getUserId());
						System.out.print("|");
						System.out.printf("%-30s",dto.getManagementUnitId());
						System.out.print("|");
						System.out.printf("%-30s", dto.getMembershipId());
						System.out.println();
					}
					
				} else if (idx.equals("6")) {
					String userStatus = null;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("---------- 생성자 상태별 관리 유닛 조회 ----------");
						System.out.println();
						System.out.println("조회할 유닛 생성자의 계정 상태를 선택하세요.");
						System.out.println();
						System.out.println("[-1번] 이전 메뉴로 돌아가기");
						System.out.println("[0번] ACTIVE (활성 사용자, 기본값)");
						System.out.println("[1번] SUSPENDED (정지된 사용자)");
						System.out.println("[2번] WITHDRAWN (탈퇴한 사용자)");
						System.out.println();
						System.out.print("입력 > ");
						String statusInput = scanner.nextLine().trim();

						int statusNumber;
						try {
							statusNumber = Integer.parseInt(statusInput);
						} catch (NumberFormatException e) {
							System.out.println("계정 상태는 숫자로 입력해야 합니다.");
							continue;
						}

						if (statusNumber == -1) {
							queryCancelled = true;
							break;
						}
						if (statusNumber == 0) {
							userStatus = "ACTIVE";
							break;
						}
						if (statusNumber == 1) {
							userStatus = "SUSPENDED";
							break;
						}
						if (statusNumber == 2) {
							userStatus = "WITHDRAWN";
							break;
						}

						System.out.println("계정 상태는 0, 1, 2 중에서 선택해야 합니다.");
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery6DTO> result = ps.getQuery6(userStatus);

					System.out.printf("%-30s","UnitID");
					System.out.print("|");
					System.out.printf("%-30s","UnitName");
					System.out.println();
					for(PhaseQuery6DTO dto : result) {
						System.out.printf("%-30s", dto.getUnitId());
						System.out.print("|");
						System.out.printf("%-30s",dto.getUnitName());
						System.out.println();
					}
					
				} else if (idx.equals("7")) {
					int minimumCount = 0;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("---------- 예약 횟수별 자원 조회 ----------");
						System.out.println();
						System.out.println("조회할 최소 예약 횟수를 입력하세요.");
						System.out.println("(1 이상의 정수)");
						System.out.println();
						System.out.println("[-1] 이전 메뉴로 돌아가기");
						System.out.println();
						System.out.print("입력 > ");
						String minimumCountInput = scanner.nextLine().trim();

						try {
							minimumCount = Integer.parseInt(minimumCountInput);
						} catch (NumberFormatException e) {
							System.out.println("잘못된 입력입니다. 1 이상의 정수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						if (minimumCount == -1) {
							queryCancelled = true;
							break;
						}
						if (minimumCount < 1) {
							System.out.println("잘못된 입력입니다. 1 이상의 정수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						break;
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery7DTO> result = ps.getQuery7FrequentlyReservedResources(minimumCount);
					System.out.printf("%-30s","ResourceID");
					System.out.print("|");
					System.out.printf("%-30s","Name");
					System.out.print("|");
					System.out.printf("%-30s","ResourceType");
					System.out.print("|");
					System.out.printf("%-30s","예약 개수");
					System.out.println();
					for(PhaseQuery7DTO dto : result) {
						System.out.printf("%-30s", dto.getResourceId());
						System.out.print("|");
						System.out.printf("%-30s",dto.getName());
						System.out.print("|");
						System.out.printf("%-30s", dto.getResourceType());
						System.out.print("|");
						System.out.printf("%-30s", dto.getReservationCount());
						System.out.println();
					}
				} else if (idx.equals("8")) {
					Long unitId = null;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("---------- 전체 대여 이력 조회 ----------");
						System.out.println();
						System.out.println("조회할 관리 유닛 고유 번호를 입력하세요.");
						System.out.println();
						System.out.println("[0] 전체 관리 유닛 조회");
						System.out.println("[-1] 이전 메뉴로 돌아가기");
						System.out.println();
						System.out.print("입력 > ");
						String unitIdInput = scanner.nextLine().trim();

						long parsedUnitId;
						try {
							parsedUnitId = Long.parseLong(unitIdInput);
						} catch (NumberFormatException e) {
							System.out.println("잘못된 입력입니다. 0 또는 양수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						if (parsedUnitId == -1) {
							queryCancelled = true;
							break;
						}
						if (parsedUnitId < 0) {
							System.out.println("잘못된 입력입니다. 0 또는 양수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						unitId = parsedUnitId == 0 ? null : parsedUnitId;
						break;
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery8DTO> result = ps.getQuery8LoanHistory(unitId);
					System.out.printf("%-30s","ResourceName");
					System.out.print("|");
					System.out.printf("%-30s","UnitName");
					System.out.print("|");
					System.out.printf("%-30s","UserName");
					System.out.print("|");
					System.out.printf("%-30s","StartedDate");
					System.out.println();
					for(PhaseQuery8DTO dto : result) {
						System.out.printf("%-30s", dto.getResourceName());
						System.out.print("|");
						System.out.printf("%-30s",dto.getUnitName());
						System.out.print("|");
						System.out.printf("%-30s", dto.getUserName());
						System.out.print("|");
						System.out.printf("%-30s", dto.getStartedDate());
						System.out.println();
					}
				} else if (idx.equals("9")) {
					String returnStatus = null;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("---------- 관리 유닛별 대여 건수 조회 ----------");
						System.out.println();
						System.out.println("조회할 대여의 반납 상태를 선택하세요.");
						System.out.println();
						System.out.println("[-1번] 이전 메뉴로 돌아가기");
						System.out.println("[0번] 반납 완료 (RETURNED)");
						System.out.println("[1번] 미반납 (NOT_RETURNED)");
						System.out.println();
						System.out.print("입력 > ");
						String returnStatusInput = scanner.nextLine().trim();

						if (returnStatusInput.equals("-1")) {
							queryCancelled = true;
							break;
						}
						if (returnStatusInput.equals("0")) {
							returnStatus = "RETURNED";
							break;
						}
						if (returnStatusInput.equals("1")) {
							returnStatus = "NOT_RETURNED";
							break;
						}

						System.out.println("잘못된 입력입니다. -1, 0, 1 중에서 선택하세요.");
					}

					if (queryCancelled) {
						continue;
					}

					System.out.printf("%-30s","UnitID");
					System.out.print("|");
					System.out.printf("%-30s","UnitName");
					System.out.print("|");
					System.out.printf("%-30s","LoanCount");
					System.out.println();
					List<PhaseQuery9DTO> result = ps.getQuery9(returnStatus);
					
					for(PhaseQuery9DTO dto : result) {
						System.out.printf("%-30s",dto.getUnitId());
						System.out.print("|");
						System.out.printf("%-30s",dto.getUnitName());
						System.out.print("|");
						System.out.printf("%-30s",dto.getReturnedLoanCount());
						System.out.println();
					}

				} else if (idx.equals("10")) {
					LocalDate selectedDate = null;
					LocalTime selectedTime = null;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("조회하려는 날짜를 입력하십시오.");
						System.out.println("연/월/일을 입력하십시오. 형식) yyyy-mm-dd | yyyy/mm/dd | yyyy mm dd | yyyy.mm.dd");
						System.out.println("[-1] 이전 메뉴로 돌아가기");
						System.out.print("입력 > ");
						String dateInput = scanner.nextLine().trim();

						if (dateInput.equals("-1")) {
							queryCancelled = true;
							break;
						}

						String[] dateParts = dateInput.split("[-/ .]");
						if (dateParts.length != 3) {
							System.out.println("날짜 정보를 잘못 입력했습니다. 날짜를 다시 입력하세요.");
							continue;
						}

						try {
							int year = Integer.parseInt(dateParts[0]);
							int month = Integer.parseInt(dateParts[1]);
							int day = Integer.parseInt(dateParts[2]);
							selectedDate = LocalDate.of(year, month, day);
							break;
						} catch (NumberFormatException | DateTimeException e) {
							System.out.println("날짜 정보를 잘못 입력했습니다. 날짜를 다시 입력하세요.");
						}
					}

					if (queryCancelled) {
						continue;
					}

					while (true) {
						System.out.println("시/분/초를 입력하십시오. 형식) hh-mm-ss | hh/mm/ss | hh mm ss | hh.mm.ss");
						System.out.println("빈 문자열 입력 시 00:00:00으로 조회합니다.");
						System.out.println("[-1] 이전 메뉴로 돌아가기");
						System.out.print("입력 > ");
						String timeInput = scanner.nextLine().trim();

						if (timeInput.equals("-1")) {
							queryCancelled = true;
							break;
						}
						if (timeInput.isEmpty()) {
							selectedTime = LocalTime.MIDNIGHT;
							break;
						}

						String[] timeParts = timeInput.split("[-/ .]");
						if (timeParts.length != 3) {
							System.out.println("시간 정보를 잘못 입력했습니다. 시간을 다시 입력하세요.");
							continue;
						}

						try {
							int hour = Integer.parseInt(timeParts[0]);
							int minute = Integer.parseInt(timeParts[1]);
							int second = Integer.parseInt(timeParts[2]);
							selectedTime = LocalTime.of(hour, minute, second);
							break;
						} catch (NumberFormatException | DateTimeException e) {
							System.out.println("시간 정보를 잘못 입력했습니다. 시간을 다시 입력하세요.");
						}
					}

					if (queryCancelled) {
						continue;
					}

					LocalDateTime timestamp = LocalDateTime.of(selectedDate, selectedTime);
					System.out.printf("%-30s","UserID");
					System.out.print("|");
					System.out.printf("%-30s","UserName");
					System.out.println();
					List<PhaseQuery10DTO> result = ps.getQuery10(timestamp);
					
					for(PhaseQuery10DTO dto : result) {
						System.out.printf("%-30s",dto.getUserId());
						System.out.print("|");
						System.out.printf("%-30s",dto.getUserName());
						System.out.println();
						
					}

				} else if (idx.equals("11")) {
					long membershipId = 0;
					boolean queryCancelled = false;

					while (true) {
						System.out.println("---------- 멤버십 벌점 이력 조회 ----------");
						System.out.println();
						System.out.println("조회할 멤버십 ID를 입력하세요.");
						System.out.println("(1 이상의 정수)");
						System.out.println();
						System.out.println("[-1] 이전 메뉴로 돌아가기");
						System.out.println();
						System.out.print("입력 > ");
						String membershipIdInput = scanner.nextLine().trim();

						try {
							membershipId = Long.parseLong(membershipIdInput);
						} catch (NumberFormatException e) {
							System.out.println("잘못된 입력입니다. 1 이상의 정수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						if (membershipId == -1) {
							queryCancelled = true;
							break;
						}
						if (membershipId < 1) {
							System.out.println("잘못된 입력입니다. 1 이상의 정수를 입력하거나 -1을 입력해 취소하세요.");
							continue;
						}

						break;
					}

					if (queryCancelled) {
						continue;
					}

					List<PhaseQuery11DTO> penalties = this.getAppContainer().getPhaseService().getQuery11(membershipId);

					System.out.printf("%-30s","기록 번호");
					System.out.print("|");
					
					System.out.printf("%-30s","벌점");
					System.out.print("|");
					System.out.printf("%-30s","사유");
					System.out.print("|");
					System.out.printf("%-30s","관련 대여 항목");

					System.out.println();
					
					if (penalties.isEmpty()) {
						System.out.println("해당 멤버십의 벌점 이력이 없습니다.");
					}

					for(PhaseQuery11DTO penalty : penalties) {

						System.out.printf("%-30s",penalty.getPenaltyId());
						System.out.print("|");
						System.out.printf("%-30s",penalty.getPointDelta());
						System.out.print("|");
						System.out.printf("%-30s",penalty.getReason());
						System.out.print("|");
						System.out.printf("%-30s",penalty.getLoanId() ==null?"없음":penalty.getLoanId());
						System.out.println();
						
						
					}

				}
			} catch (NoSuchElementException e) {
				throw e;
			} catch(NumberFormatException e) {
				System.out.println("입력 값이 잘못 되었습니다.");
			} catch (Exception ea) {
				ea.printStackTrace();
				
				System.out.println("로직 처리 중에 오류가 발생하였습니다.");
			}

		}

		return true;

	}

}
