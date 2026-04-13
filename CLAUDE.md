# CT Jenkins Plugin - CLAUDE.md

CT(Controller Tester) 회귀 테스트 도구를 Jenkins CI/CD 환경에서 사용할 수 있도록 하는 Jenkins 플러그인.
외부 CT CLI를 Command 패턴으로 호출하여 프로젝트 임포트, 테스트 실행, 커버리지 분석, AI 기반 테스트 생성/셀프힐링을 수행한다.

---

## 빌드 & 테스트

```bash
mvn clean package              # 빌드 -> target/*.hpi 생성
mvn test                       # 테스트 실행
mvn hpi:run                    # 로컬 Jenkins 인스턴스로 실행 (work/ 디렉터리)
```

- Java 11 (컴파일 타겟), CI에서는 JDK 17 사용
- Jenkins LTS 2.401.3 기반, 패키징: HPI
- 테스트 프레임워크: JUnit 4 + AssertJ + Jenkins Test Harness (JenkinsRule)

---

## 커밋 컨벤션

한글 접두사 사용, 이슈 트래커 번호 포함:
- `기능: CT2512-xxx 설명` (feature)
- `버그: CT2512-xxx 설명` (bugfix)
- `리팩토링: CT2512-xxx 설명` (refactor)
- `스타일: CT2512-xxx 설명` (style/i18n)
- `기타: CT2512-xxx 설명` (chore)
- `테스트: CT2512-xxx 설명` (test)

---

## 핵심 아키텍처

### 빌드 실행 흐름 (가장 중요)

```
CTBuildWrapper.setUp()          # 1. 환경 설정 (CT 경로, 라이선스, AI 서버 등록)
  |
CTDefaultBuilder.perform()      # 2. 빌드 스텝 진입점
  |
  +-> CTCommandExecutor 생성     # 3. 명령 실행기 (Launcher.ProcStarter 래핑)
  +-> DefaultBuildPerformer      # 4. IBuildOption들을 순서대로 실행
       |
       +-> ProjectSettingOption   # 프로젝트 임포트 (General/Team)
       +-> SourceCodeUpdateOption # Git 소스 동기화 (선택)
       +-> TestExecutionOption    # 테스트 실행 + 셀프힐링 (선택)
       +-> AIExecutionOption      # AI 테스트 생성/셀프힐링 (선택)
       +-> ReportOption           # 보고서 설정
```

### 주요 설계 패턴

| 패턴 | 적용 위치 | 설명 |
|------|----------|------|
| **Command** | `Command` 인터페이스 + 9개 구현체 | CT CLI 호출을 캡슐화. `getCommand(isLinux)` -> `ArgumentListBuilder` |
| **Strategy** | `IBuildOption` 인터페이스 + 5개 구현체 | 빌드 옵션별 실행 로직 분리 |
| **Factory** | `CTProject.create()` | GeneralProject / TeamProject 분기 생성 |
| **Builder (Fluent)** | `CommandHandler.IniOption` | `.synchronize().analyze().testExecution()` 체이닝 |
| **Descriptor** | 각 Builder/Publisher의 `DescriptorImpl` | Jenkins 설정 UI 바인딩 + 폼 검증 |

---

## 반드시 알아야 할 제약

### CTCommandExecutor는 CT 설치 경로에서 실행된다

**상황**: 모든 CT CLI 커맨드 실행 시

**규칙**: `cmdProcStarter.pwd(ctPath)` — 작업 디렉터리가 Jenkins workspace가 아니라 CT 설치 경로(`$CTPATH`)임.
workspace 경로는 커맨드의 인자(`-w`, `-g` 등)로 별도 전달한다.

### Command 인터페이스의 OS 분기

**상황**: 새 Command 구현 시

**규칙**: `getCommand(boolean isLinux)` 메서드에서 반드시 OS별 분기 처리해야 한다.
- Linux: `./csc` 로 시작
- Windows: `cmd.exe /C csc` 로 시작
- 한국어가 아닌 로케일에서는 `-nl en_us` 추가

```java
// Command 인터페이스의 getBaseCommandBuilder()가 이 패턴을 처리
// 새 커맨드는 getConfigurationCommandBuilder() 또는 getExecutionCommandBuilder()를 활용
```

### CT 버전에 따른 기능 분기

**상황**: 새 기능 추가 시

**규칙**: `CTVersionValidator`로 CT 설치 버전을 확인한다. plugins 디렉터리의 `com.codescroll.ut_YYYY.MM` 디렉터리명에서 버전을 추출한다.
- 소스 동기화: CT 2024.12 이상
- AI 테스트 생성/셀프힐링: CT 2025.12 이상

### API 키는 반드시 Hudson Secret으로 관리

**상황**: AI 서비스 API 키 처리 시

**규칙**: `Secret.fromString()`으로 저장, `getPlainText()`로 사용. 절대 String으로 직접 저장하지 않는다.

### BaseWorkPath.initWorkspace()는 workspace를 완전 삭제한다

**상황**: `CTBuildWrapper.setUp()` 에서 호출

**규칙**: `workspace.deleteRecursive()` 후 디렉터리 구조를 새로 생성한다. 이전 빌드 데이터가 필요한 로직은 이 시점 이전에 처리해야 한다.

### FreeStyleProject에서만 Publisher 자동 등록

**상황**: `CTDefaultBuilder.perform()` 에서 `addArtifact()` 호출

**규칙**: `run.getParent() instanceof FreeStyleProject` 체크 후에만 ArtifactArchiver, CTPublisher, CTTestResultArchiver를 자동 추가한다. Pipeline 잡에서는 사용자가 직접 설정해야 한다.

### AI 결과 파일은 .ctson 형식

**상황**: AI 실행 결과 파싱 시

**규칙**: CT가 생성하는 결과 파일은 `.ctson` 확장자(실체는 JSON). Gson으로 역직렬화한다.
- `ai-result/SelfHealingResults.ctson` -> `AISelfHealingResult`
- `ai-result/TestGenerationResults.ctson` -> `AITestCreationResult`

---

## Jenkins 워크스페이스 디렉터리 구조

`BaseWorkPath`가 빌드마다 아래 구조를 생성한다:

```
{workspace}/
├── ct/
│   ├── ini/sample_cli.ini        # INI 설정 파일 (환경변수 치환)
│   ├── global/CodeScroll/        # 전역 데이터 (라이선스, 파서 설정, AI 모델)
│   ├── report/                   # 생성된 보고서 (HTML/PDF, Jenkins XML)
│   ├── workspace/                # CT 프로젝트 워크스페이스
│   └── temp/sources/             # Git 클론 소스
├── ai-result/
│   ├── SelfHealingResults.ctson
│   ├── TestGenerationResults.ctson
│   ├── AI-self-healing-code-based-tests/   # -> .zip으로 압축
│   └── AI-generated-code-based-tests/      # -> .zip으로 압축
└── self-healing/
    └── self-healing_result.json
```

---

## Jenkins UI(Jelly) 구조

Jelly 파일은 대응하는 Java 클래스와 같은 리소스 경로에 위치한다:
- `config.jelly` -> Descriptor의 설정 폼
- `index.jelly` -> Action의 결과 페이지
- `summary.jelly` -> 빌드 요약 표시

**커스텀 태그 네임스페이스**:
- `xmlns:e="/com/codescroll/plugins/controllertester/coverage/ct/tags"` (커버리지)
- `xmlns:t="/com/codescroll/plugins/controllertester/testresult"` (테스트 결과)

**AJAX 엔드포인트**: `@JavaScriptMethod` 어노테이션으로 ECharts 트렌드 차트 데이터를 제공한다.
- `CTTestResultProjectAction.getTestResultTrend()`
- `History.getTestResultTrend()`

**폼 검증**: `@RequirePOST doCheck*()` 메서드 -> `FormValidation` 반환

**i18n**: `.properties` + `_ko.properties` 파일 쌍. Jelly에서 `${%key}` 구문으로 참조.

---

## 유사 클래스 선택 가이드

| 선택지 A | 선택지 B | A를 쓸 때 | B를 쓸 때 |
|---------|---------|---------|---------|
| `CTDefaultBuilder` | `CTCommandBuilder` | 표준 빌드 플로우 (프로젝트 설정~보고서) | 사용자 정의 CT CLI 커맨드 직접 실행 |
| `GeneralProject` | `TeamProject` | 로컬 파일 시스템의 CT 프로젝트 | 팀 서버에 있는 CT 프로젝트 |
| `TestExecutionOption` | `AIExecutionOption` | 전통적 셀프힐링 (CT 자체 기능) | AI 기반 코드 레벨 테스트 생성/셀프힐링 |
| `CTPublisher` | `CTTestResultArchiver` | 커버리지 리포트 (CoverageResult.xml) | 테스트 결과 리포트 (TestResult.xml) |
| `CTBuildAction` | `CTProjectAction` | 단일 빌드의 커버리지 데이터 | 프로젝트 전체의 커버리지 트렌드 |

---

## AI 서비스 통합

`AIService` enum: `ALIRA`, `OPENAI`, `ANTHROPIC`, `GOOGLE`

- 모델 목록은 CT 설치 경로의 `models` 파일에서 INI 형식으로 읽음 (`AIUtil.parse()`)
- 모델 드롭다운은 CT 경로 입력 시 동적 렌더링 (`doFill*ModelItems()`)
- 모델 파일 탐색 순서: 전역 경로(`CT_RESOURCE_PATH` 또는 CT 상위 `global/`) -> CT 설치 경로 `plugins/com.codescroll.ai_*/config/models`

---

## 주요 빌드 아티팩트 패턴

```
ct/report/TestReport*.*                    # 테스트 보고서 (HTML/PDF)
ct/report/Jenkins/TestResult.xml           # JUnit 형식 테스트 결과
ct/report/Jenkins/CoverageResult.xml       # JaCoCo 형식 커버리지
self-healing/**                            # 셀프힐링 결과
**/AI-*.zip                                # AI 생성 테스트 압축 파일
```
