# Git 작업 가이드

Phase 4는 `develop`에 올려둔 Phase 3 코드를 기준으로 각자 작업한 뒤, 완성된 기능부터 합치는 방식으로 진행합니다.

## 1. 브랜치 구성

| 브랜치 | 용도 |
| --- | --- |
| `main` | 최종 제출용 |
| `develop` | **기본 브랜치(Default Branch)**, 공통 코드 및 기능 통합·테스트 |
| `feature/A` | A 담당: Account, Unit, Resource, Announcement |
| `feature/B` | B 담당: Penalty, Loan |

- 저장소 기본 브랜치는 GitHub **Settings → Default branch**에서 `develop`으로 설정합니다.
- 프로젝트를 A/B 폴더로 따로 복사하지 않고, 같은 디렉터리 구조를 사용합니다.
- 작업 중인 코드는 각자 브랜치에 Push하고, 동작 확인이 끝난 기능부터 PR로 `develop`에 병합합니다.
- `main`과 `develop`에 직접 Push하지 않고, PR로 병합합니다. `main`은 최종 제출용으로 유지합니다.

## 2. 처음 시작할 때

저장소에 Phase 3 소스와 `COLLABORATION.md`, `GIT_WORKFLOW.md`가 `develop`에 올라온 뒤 각자 시작합니다. 저장소를 처음 받는 경우:

```bash
git clone <REPOSITORY_URL>
cd <REPOSITORY_DIRECTORY>
git switch develop
git pull origin develop

# A 담당
git switch -c feature/A
git push -u origin feature/A
```

B 담당자는 위 명령의 `feature/A`를 `feature/B`로 바꾸면 됩니다. 이미 원격 브랜치가 있다면 `git fetch origin` 후 `git switch --track origin/feature/A`처럼 받아서 사용합니다.

## 3. 평소 작업

```bash
git status
git add <수정한_파일_또는_폴더>
git commit -m "feat: add unit list JSP"
git push
```

커밋 메시지는 `feat`, `fix`, `docs`, `refactor`, `test` 등을 사용하면 됩니다. 서로 작업 내용을 알아볼 수 있는 정도면 충분합니다.

각자 본인의 GitHub 계정에 등록된 이메일로 커밋해야 기여자 기록이 구분됩니다. 처음 한 번 확인합니다.

```bash
git config user.name
git config user.email
```

담당 JSP와 관련 Java 파일 위주로 수정하고, 공통 `Service`, `Repository`, `DTO`나 DB 구조를 변경할 일이 생기면 먼저 공유해주세요. DB 비밀번호, 빌드 결과물(`.class`, `bin/`, `target/`), `.metadata/`, 테스트용 업로드 파일은 커밋하지 않습니다.

## 4. develop에 합치기

기능 하나가 정상 동작하면 아래 순서로 진행합니다.

1. 자신의 브랜치에 커밋하고 Push합니다.
2. GitHub에서 **base:** `develop` **/ compare:** `feature/A` **또는** `feature/B` 로 PR을 생성합니다.
3. 상대방이 수정 파일과 공통 코드 변경 여부를 확인합니다.
4. 충돌이 있으면 해결하고, 컴파일·기능 테스트 후 **Create a merge commit**으로 병합합니다. 개별 커밋 기록을 보존하기 위해 `Squash and merge`는 사용하지 않습니다.
5. 다음 작업을 시작하기 전에 최신 `develop`을 자신의 브랜치에 반영합니다.

예를 들어 A 브랜치에서:

```bash
git switch feature/A
git fetch origin
git merge origin/develop
# 충돌이 나면 파일 수정 후 git add, git commit
git push
```

`feature/A`, `feature/B`를 계속 사용하는 동안 이 과정을 반복합니다. 마지막에 몰아서 합치지 말고 로그인, Unit 목록, 예약 등 기능 단위로 조금씩 합치는 편이 좋습니다.

## 5. 충돌이 생기면

같은 파일의 비슷한 부분을 수정하면 Git이 자동으로 합치지 못할 수 있습니다. 이때는 충돌 표시(`<<<<<<<`, `=======`, `>>>>>>>`)를 보고 어느 변경이 필요한지 확인한 뒤 직접 수정합니다.

충돌 해결 후에는 반드시 다시 컴파일하고 관련 기능을 실행해 봅니다. **Git에서 충돌이 없더라도 기능이 정상 동작한다는 뜻은 아니므로** `develop`에서 통합 테스트를 진행합니다.

공통 메서드의 인자·반환형이나 DB 테이블 구조를 바꿀 때는 상대방과 먼저 상의합니다.

## 6. 마무리

1. `develop`에서 JSP 화면, Oracle 연동, 세션·권한, 동시성 제어를 함께 테스트합니다.
2. 문제가 없으면 `develop` → `main` PR을 생성해 병합합니다.
3. `main` 기준으로 제출 ZIP을 만들고, 다른 환경에서도 실행되는지 확인합니다.
4. GitHub 저장소 주소와 Contributors Graph, 실행 README, 동시성 설명, 데모 영상을 준비합니다.

### Contributors Graph 확인

- GitHub 저장소에서 **Insights → Contributors**로 이동합니다.
- `develop`을 기본 브랜치로 사용하므로, 각자의 기능 브랜치 커밋이 `develop`에 병합된 후 기여자 그래프에 집계될 수 있습니다. Push만 하고 아직 병합하지 않은 커밋은 표시되지 않을 수 있습니다.
- 커밋 작성자 이메일이 GitHub 계정에 연결되어 있어야 작성자별로 구분됩니다. 그래프 반영에는 시간이 걸릴 수 있습니다.
- 제출할 `Team2-task1.txt`에는 저장소 주소와 Contributors Graph 주소를 기록합니다.

```text
Repository: https://github.com/<OWNER>/<REPOSITORY>
Contributors: https://github.com/<OWNER>/<REPOSITORY>/graphs/contributors
```

저장소가 Private이면 평가자가 확인할 수 있도록 접근 권한을 준비하고, 그래프 화면이 열리는지도 제출 전에 확인합니다.
