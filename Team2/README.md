# Team2 웹 프로젝트

Phase 3의 `Team2` Java 패키지를 복사해 둔 Phase 4 웹 프로젝트 기본 구조입니다. 기존 Java 파일의 내용과 패키지명은 수정하지 않았습니다.

## 구성
- `src/main/java/Team2/{DTO,Exception,Global,Repository,Service}`: Phase 3에서 가져온 기존 코드
- `src/main/java/Team2/Controller`: 앞으로 작성할 Servlet. A는 `Account`, `Unit`, `Resource`, `Announcement`; B는 `Penalty`, `Loan`
- `src/main/java/Team2/Web`: 공통 웹 초기화/필터 등의 Java 클래스 위치 (A 주도, 변경 공유)
- `src/main/webapp/WEB-INF/views`: 기능별 JSP 화면. Servlet에서 forward하여 사용
- `src/main/webapp/css`, `js`, `images`: 공통 정적 리소스
- `pom.xml`: JDK 17 / Tomcat 10.1 기준 예시 Maven WAR 설정

## 폴더 구조

```text
Team2/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── Team2/
        │       ├── Controller/
        │       │   ├── Account/        # A
        │       │   ├── Unit/           # A
        │       │   ├── Resource/       # A
        │       │   ├── Announcement/   # A
        │       │   ├── Penalty/        # B
        │       │   └── Loan/           # B
        │       ├── DTO/                 # Phase 3 코드
        │       ├── Exception/           # Phase 3 코드
        │       ├── Global/              # DatabasePool 등
        │       ├── Repository/          # Phase 3 코드
        │       ├── Service/             # Phase 3 코드
        │       └── Web/                 # 공통 초기화
        └── webapp/
            ├── WEB-INF/
            │   └── views/
            │       ├── account/         # A
            │       ├── Unit/            # A
            │       ├── Resource/        # A
            │       ├── Announcement/    # A
            │       ├── Penalty/         # B
            │       └── Loan/            # B
            ├── css/
            ├── js/
            ├── images/
            └── index.jsp
```

`Controller`와 `WEB-INF/views`는 담당 기능별로 나누고, `Service`·`Repository`·`DTO`는 기존 패키지를 함께 사용합니다. 빈 폴더는 작업하면서 파일을 추가하면 됩니다.

## 실행 준비
1. `mvn clean package`로 `target/Team2.war`를 만들 수 있는지 확인합니다. Maven 설치와 의존성 다운로드가 필요합니다.
2. WAR를 Tomcat 10.1에 배포합니다. 현재는 실행 가능한 Servlet/JSP 기능이 없는 **폴더·기존 Java 코드 준비 단계**입니다.
3. A가 기존 `CUI/SystemMemory/AppContainer.java`를 참고하여 웹 전용 초기화 코드를 구현합니다. `FormMemory` 같은 콘솔 사용자 상태는 웹에서 공유하지 않습니다.
4. B가 `Team2/Global/DatabasePool.java`의 커넥션 회수·트랜잭션 정리·동시 요청 동작을 검토합니다.
5. DB 접속 정보는 로컬 환경 변수 또는 추적하지 않는 설정 파일로 관리합니다. `DatabasePool`은 현재 원본 상태이므로 연결 설정은 아직 웹 앱에 연결되지 않았습니다.

## 기존 Phase 3에서 제외한 항목
- `src/CUI/`, `src/Team2/Phase2/`: 웹 실행에 필요 없는 콘솔·Phase 2 코드. 원본은 저장소의 `Team2-Phase3`에서 참고
- `bin/`, `lib/*.jar`: 빌드 산출물과 외부 JAR. Maven 의존성으로 대체

## 협업 시 주의사항
`Controller`가 HTTP 요청·세션·권한을 처리하고 JSP는 화면 출력에 집중합니다. 기존 `Service`와 `Repository`를 재사용합니다. Maven을 사용하지 않기로 한다면 폴더 구조는 유지하고 각자 수업에서 사용한 Tomcat/JAR 설정을 적용할 수 있습니다.
