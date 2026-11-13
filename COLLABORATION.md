# Team 2 - Phase 4 공동 개발 규약

Phase 3에서 작성한 Java/JDBC 프로그램을 Servlet + JSP 기반 웹사이트로 옮긴다. 기존 Service, Repository, DTO는 최대한 재사용하고, 기능과 DB 연동을 먼저 완료한 뒤 화면을 정리한다.

## 1. 개발 환경 및 작업 분담

- Java, JSP, JDBC, Oracle DB, Apache Tomcat을 사용한다. JDK 17, Tomcat 10.1, Oracle 19c 등 수업 및 Phase 3에서 사용한 환경을 기준으로 진행한다.
- 각자 기존 로컬 Oracle DB를 사용한다. DB 스키마를 변경하면 변경된 SQL과 적용 방법을 공유한다.
- 기존 `Team2.Service`, `Team2.Repository`, `Team2.DTO`의 패키지명과 주요 메서드는 가능한 한 유지한다.

| 담당  | 작업 범위                                                            | 주요 내용                     |
| --- | ---------------------------------------------------------------- | ------------------------- |
| A   | Account (1~2), Unit (3~7), Resource (8~10), Announcement (21~23) | 로그인·회원가입, 유닛·자원·공지 관리     |
| B   | Penalty (11~14), Loan (15~20)                                    | 페널티·제한, 예약·대여·반납, 동시성 테스트 |
| 공동  | 공통 코드 검토, 통합 테스트                                                 | Servlet/JSP 연동 및 최종 실행 확인         |

### 공통 Java 코드 담당

| 파일·영역 | 담당 | 작업 내용 |
| --- | --- | --- |
| `AppContainer` 및 웹 초기화 | A | Servlet에서 기존 Service를 사용할 수 있도록 구성 |
| `DatabasePool` | B | DB 연결·반환 및 트랜잭션 처리 검토 |
| `Service` | 각 기능 담당 | 담당 기능의 비즈니스 로직 수정 |
| `Repository` | 각 기능 담당 | SQL 수정 및 필요한 기능 추가 |
| `DTO` | 각 기능 담당 | 필요한 경우 수정하고 변경사항 공유 |

공통 파일을 수정하거나 다른 담당자가 사용하는 메서드의 인자·반환값을 바꿀 때는 먼저 알린다. `develop`에 병합한 뒤에는 영향을 받는 기능을 함께 확인한다.

## 2. Git 및 파일 관리

- `develop`에 Phase 3 소스와 공통 문서를 올린 후 각자 `feature/A`, `feature/B`에서 개발한다.
- 기능이 작동하는 단위로 PR을 만들어 `develop`에 병합한다. 통합 테스트가 끝나면 `main`으로 병합한다.
- Java 공통 코드는 한 벌만 유지하고, Servlet과 JSP는 담당 기능에 따라 폴더를 구분한다. 프로젝트 전체를 A/B 폴더로 중복 복사하지 않는다.
- Git 명령어와 병합 방법은 [GIT_WORKFLOW.md](GIT_WORKFLOW.md)를 참고한다.

웹 프로젝트 `Team2/` 아래 `src/main/java/Team2/Controller/`에 Servlet을, `src/main/java/Team2/`의 기존 패키지에 Service·Repository·DTO 등을 둔다. JSP는 `src/main/webapp/WEB-INF/views/` 아래 담당 기능별로 정리한다. `WEB-INF`에 둔 JSP는 Servlet을 통해 표시한다.

## 3. Servlet / JSP 및 요청 규약

요청 처리는 Servlet에서 하고 JSP는 화면 출력에 사용한다. Spring 등 별도 프레임워크는 사용하지 않고 수업에서 사용한 Tomcat 환경을 그대로 활용한다.

- **Servlet (`Controller`)**: GET/POST 요청 처리, 파라미터 확인, 세션·권한 검사, Service 호출, 화면 이동
- **JSP**: 목록·상세 정보 출력 및 입력 폼. DB 접근이나 상태 변경 로직은 작성하지 않는다.
- **Service / Repository**: Phase 3의 비즈니스 로직과 JDBC 코드를 최대한 재사용한다.
- GET은 조회와 페이지 이동, POST는 가입·등록·수정·삭제·예약·반납 등 데이터 변경에 사용한다.
- 조회 결과는 Servlet에서 `request.setAttribute()`로 전달하고 JSP로 `forward()`한다.
- POST 처리에 성공하면 목록 또는 상세 URL로 Redirect한다. 실패하면 필요한 오류 메시지를 보여준다.
- 기존 `*_perform.jsp` 방식은 사용하지 않고, POST 처리도 Servlet에서 담당한다.
- Servlet은 Tomcat 10.1 기준 `jakarta.servlet.*`를 사용한다.
- 로그인 성공 시 `HttpSession`의 `userId`에 사용자 ID(`Long`)를 저장하고, 로그아웃 시 세션을 종료한다.
- Unit 관련 URL은 `unitId`를 사용하고, POST 요청에서는 필요한 ID를 폼 데이터로 전달한다.

| 파라미터 | 용도 |
| --- | --- |
| `userId` | 로그인 세션의 사용자 ID. 요청 파라미터만으로 사용자 확인을 하지 않음 |
| `unitId` | 유닛 ID |
| `resourceId` | 자원 ID |
| `membershipId` / `dstMembershipId` | 멤버 ID / 강퇴 대상 멤버 ID |
| `reservationId` / `loanId` | 예약 ID / 대여 ID |
| `noticeId` | 공지 ID |
| `inviteCode` | 유닛 생성·참여 시 초대코드 |

Controller는 `Account/`, `Unit/`, `Resource/`, `Announcement/`, `Penalty/`, `Loan/`으로 나누고, JSP도 같은 기능별 폴더를 사용한다. 요청 URL은 `/unit/list`, `/loan/reserve`처럼 Servlet에 매핑하며, URL과 파일명의 대소문자는 일관되게 사용한다.

## 4. 로그인 및 Unit 정책

Phase 3의 사용자 ID 기반 로그인을 우선 재사용한다. 이는 비밀번호를 확인하는 인증 방식이 아니므로 **로컬 과제 시연용**으로만 사용하며, 실제 외부 서비스에 그대로 공개하지 않는다.

### Unit 공개·참여 방식

- 초대코드가 없으면 **공개 Unit**, 초대코드가 있으면 **비공개 Unit**이다.
- 공개 Unit은 로그인한 사용자가 초대코드 없이 참여할 수 있다.
- 비공개 Unit은 올바른 초대코드를 입력해야 참여할 수 있다.
- Unit 생성 시 초대코드를 입력하지 않으면 `NULL`로 저장한다. Phase 3의 초대코드 자동 생성 동작은 이 정책에 맞춰 수정한다.
- 이미 참여한 사용자는 중복 가입할 수 없다.

### Unit 접근 권한

아래의 '비회원'은 **서비스에 로그인했지만 해당 Unit에는 가입하지 않은 사용자**를 뜻한다.

| 기능 | 비회원 | 일반 회원 | 관리자 |
| --- | --- | --- | --- |
| Unit 목록 조회 | 가능 | 가능 | 가능 |
| Unit 기본 정보 조회 | 가능 | 가능 | 가능 |
| Unit 참여 | 가능 | 이미 참여 | 이미 참여 |
| Unit 내부 자원 목록 | 불가 | 가능 | 가능 |
| 예약·대여 | 불가 | 가능 | 가능 |
| 공지사항 조회 | 불가 | 가능 | 가능 |
| 페널티 조회 | 불가 | 본인 관련 정보 | 관리 범위 내 가능 |
| 자원 등록·삭제 | 불가 | 불가 | 가능 |
| Unit 회원 강퇴 | 불가 | 불가 | 가능 |
| Unit 삭제 | 불가 | 불가 | 가능 |

Unit 참여 여부와 관리자 권한은 기존 Membership 정보를 기준으로 확인한다. 메뉴나 버튼을 숨기는 것만으로 끝내지 않고, 실제 요청을 처리하는 Servlet에서도 세션·권한·대상 Unit을 확인한다. 중요한 데이터 변경은 Service에서도 관련 조건을 검증한다.

## 5. DB 및 테스트

- Phase 2의 DB 스키마를 기준으로 개발한다. JDBC 접속 비밀번호, 개인 설정, `.class`, `bin/`, 실제 업로드 사진 등은 Git에 올리지 않는다.
- `DatabasePool`이 웹 환경에서 연결을 정상 반환하는지, 트랜잭션이 끝나지 않은 상태로 연결을 재사용하지 않는지 확인한다.
- 예약·대여는 서로 다른 두 세션에서 동시에 요청해 중복 처리 여부와 `COMMIT`/`ROLLBACK` 결과를 확인한다.
- 사용자에게는 필요한 오류 내용만 표시하고 SQL 상세 오류나 DB 접속 정보는 노출하지 않는다.

## 6. 개발하면서 정할 사항

- [ ] 강퇴·유닛 삭제·자원 삭제의 세부 동작과 예외 처리
- [ ] 반납 사진의 업로드·저장·조회 방식 및 관리자 대여 조회 화면
- [ ] 로그인 후 첫 화면과 공통 메뉴 구성
- [ ] 오류 메시지 표시 방식 및 공통 CSS

디자인은 기능 통합 후 맞춘다. README, 동시성 설명, 시연 영상과 발표 자료도 개발 마무리 단계에서 나누어 준비한다. 공통 규약이 바뀌면 문서를 수정하고 상대방에게 공유한다.
