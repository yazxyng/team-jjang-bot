# 팀장봇 (Team jjang Bot)

팀 프로젝트의 작업, 담당자, 진행 상황을 한곳에서 관리하고 일정 위험을 분석하는 웹 서비스

프로젝트를 등록하면 역할과 일정을 자동으로 배정하고(PLAN), Monte Carlo 시뮬레이션으로 마감 준수 확률을 계산합니다(SIMULATE).
진행 상황을 기록하다가(TRACK) 확률이 떨어지면 알려주고(RISK), 효과가 있는 대안을 제안해(RESCUE) 계획에 바로 적용합니다(APPLY).

## 기술 스택

| 구분 | 기술 |
|---|---|
| Frontend | JavaScript, React, React Router |
| Frontend Build | Vite, pnpm |
| Backend | Java 17, Spring Boot, Spring Data JPA |
| Backend Build | Maven |
| Database | Supabase (PostgreSQL), Flyway |
| Deploy | Vercel, Render (Docker) — [배포 방법](backend/docs/deploy.md) |
| Test | JUnit, H2, Vitest |
| Code Check | Oxlint |

## 기능 및 개발 현황

<details>
<summary><strong>주요 기능 · 개발 목표</strong></summary>

### 프로젝트·팀원 관리

- 프로젝트 생성 및 목록·상세 조회
- 프로젝트 이름·설명 및 마감일 관리
- 프로젝트별 팀원 등록 및 역할 관리
- 작업 담당자 지정

### 작업·진행 상황 관리

- 프로젝트별 작업 등록 및 조회
- 낙관·보통·비관의 3점 작업시간 추정
- 작업별 진행률과 메모 기록
- 진행률 변경 이력 조회
- 작업 간 의존관계 관리

### AI·일정 위험 분석

- AI 작업 분해(WBS) 초안 생성
- Monte Carlo 기반 마감 내 완료 가능성 추정
- 일정에 영향을 주는 주요 작업 분석
- 진행 상황 변경에 따른 일정 위험 재계산
- 계획 변경 전후의 What-if 비교

위 목록은 전체 개발 목표이며, 모두 구현된 상태는 아닙니다.

</details>

<details>
<summary><strong>백엔드 구현 상태</strong></summary>

- [x] Spring Boot 기본 구조 구성
- [x] Project, Member, Task, TaskProgress 도메인 구현
- [x] Supabase(PostgreSQL) 연결 설정과 Flyway 마이그레이션
- [x] 프로젝트 생성 및 목록·상세 조회 API
- [x] 프로젝트 이름·설명 수정 API
- [x] 프로젝트별 팀원 등록·조회 API
- [x] 프로젝트별 작업 등록·조회 API
- [x] 작업 제목·3점 예상 시간 수정 API
- [x] 작업 담당자 변경 및 지정 해제 API
- [x] 진행률 이력이 없는 작업 삭제 API
- [x] 진행률 기록 및 이력 조회 API
- [x] 작업·담당자의 프로젝트 소속 검증
- [x] 입력값 검증 및 공통 오류 응답
- [x] React 연동을 위한 CORS 설정
- [x] H2 기반 HTTP 통합 테스트
- [x] 프로젝트 마감일 수정 API
- [ ] 프로젝트 삭제
- [x] 팀원 정보 수정 API
- [ ] 팀원 삭제
- [x] 아이디·비밀번호 회원가입, 로그인, 로그아웃 API
- [x] 프로젝트 참여자만 접근 허용, 초대 링크
- [ ] 비밀번호 찾기·변경, 계정과 팀원 연결
- [x] 작업 의존관계 등록·조회·해제 API (순환 검사 포함)
- [x] 프로젝트 유형별 기본 작업 생성과 역할 자동 배정
- [x] 위험 이력, RESCUE 대안 제안·적용, 오늘의 작업, 팀 신호 API
- [x] 매일 0시 5분 위험도 재계산
- [ ] AI 작업 분해 기능
- [x] Monte Carlo 일정 시뮬레이션
- [ ] 이메일·웹 푸시 알림, 지도교사용 대시보드
- [x] 운영용 데이터베이스 및 마이그레이션 구성

구현 완료는 백엔드 API 기준이며, React 화면 연결 여부는 프론트엔드 구현 상태에 별도로 표시합니다.

</details>

<details>
<summary><strong>프론트엔드 구현 상태</strong></summary>

- [x] React + JavaScript + Vite 기본 구조 구성
- [x] React Router 기반 화면 분리
- [x] 도메인별 API 호출 로직 분리
- [x] 프로젝트 목록·생성·상세 화면
- [x] 프로젝트 상세 화면의 팀원·작업 조회
- [x] 로딩·빈 목록·연결 오류 안내
- [x] 잘못된 주소 처리
- [x] API 통신 테스트
- [x] 팀원 등록·수정 및 역할 배정 결과 화면
- [x] 작업 등록·수정·연결·제외 화면
- [x] 진행률 입력 및 이력 화면
- [x] 일정과 마감 준수 확률 화면
- [x] RESCUE, Risk History, 오늘의 작업, 팀 신호 화면
- [x] 회원가입·로그인·팀 초대 화면

</details>

## 개발 가이드

<details>
<summary><strong>프로젝트 구조</strong></summary>

```text
team-jjang-bot/
├── backend/
│   ├── src/main/java/com/teamjjang/
│   │   ├── common/       # 공통 오류 처리
│   │   ├── config/       # CORS 설정
│   │   ├── project/      # 프로젝트
│   │   ├── member/       # 프로젝트 참여자
│   │   ├── task/         # 작업 및 시간 추정
│   │   ├── progress/     # 진행률 이력
│   │   ├── plan/         # 자동 배정, 일정 조회, 오늘의 작업
│   │   ├── risk/         # 위험 이력, RESCUE, 팀 신호
│   │   └── simulation/   # 순수 Java 일정 계산기
│   ├── src/main/resources/
│   ├── src/test/
│   └── docs/
└── frontend/
    └── src/
        ├── app/          # 라우팅 및 데이터 로딩
        ├── pages/        # 페이지
        ├── components/   # 공통 컴포넌트
        ├── features/     # 도메인별 API
        ├── lib/          # 공통 HTTP 요청 처리
        └── styles/       # 공통 스타일
```

</details>

<details>
<summary><strong>백엔드 API 및 입력 기준</strong></summary>

| 기능 | 메서드 | 경로 |
|---|---|---|
| 회원가입 · 로그인 | POST | `/api/auth/signup`, `/api/auth/login` |
| 로그아웃 | POST | `/api/auth/logout` |
| 초대 코드 만들기 | POST | `/api/projects/{projectId}/invite` |
| 초대 확인 · 참여 | GET, POST | `/api/invites/{code}` |
| 프로젝트 목록 조회 | GET | `/api/projects` |
| 프로젝트 생성 | POST | `/api/projects` |
| 프로젝트 상세 조회 | GET | `/api/projects/{projectId}` |
| 프로젝트 이름·설명 수정 | PATCH | `/api/projects/{projectId}` |
| 프로젝트 마감일 수정 | PATCH | `/api/projects/{projectId}/deadline` |
| 팀원 목록 조회 | GET | `/api/projects/{projectId}/members` |
| 팀원 등록 | POST | `/api/projects/{projectId}/members` |
| 작업 목록 조회 | GET | `/api/projects/{projectId}/tasks` |
| 작업 등록 | POST | `/api/projects/{projectId}/tasks` |
| 작업 제목·예상 시간 수정 | PATCH | `/api/projects/{projectId}/tasks/{taskId}` |
| 작업 담당자 변경·해제 | PATCH | `/api/projects/{projectId}/tasks/{taskId}/assignee` |
| 작업 삭제 | DELETE | `/api/projects/{projectId}/tasks/{taskId}` |
| 진행률 이력 조회 | GET | `/api/projects/{projectId}/tasks/{taskId}/progress` |
| 진행률 기록 | POST | `/api/projects/{projectId}/tasks/{taskId}/progress` |
| 작업 제외·다시 포함 | PATCH | `/api/projects/{projectId}/tasks/{taskId}/excluded` |
| 선행 작업 조회·연결 | GET, POST | `/api/projects/{projectId}/tasks/{taskId}/dependencies` |
| 선행 작업 연결 해제 | DELETE | `/api/projects/{projectId}/tasks/{taskId}/dependencies/{predecessorTaskId}` |
| 팀원 정보 수정 | PATCH | `/api/projects/{projectId}/members/{memberId}` |
| 프로젝트·팀원·계획 한 번에 생성 | POST | `/api/projects/setup` |
| 기본 작업 생성·미배정 작업 배정 | POST | `/api/projects/{projectId}/plan` |
| 일정과 마감 준수 확률 | GET | `/api/projects/{projectId}/overview` |
| 오늘의 작업 | GET | `/api/projects/{projectId}/today` |
| RESCUE 대안 조회 | GET | `/api/projects/{projectId}/rescue` |
| RESCUE 대안 적용 | POST | `/api/projects/{projectId}/rescue/apply` |
| 위험 이력 | GET | `/api/projects/{projectId}/risk-history` |
| 팀 신호 | GET | `/api/projects/{projectId}/signals` |

### 입력 및 처리 기준

- 회원가입·로그인을 뺀 모든 API는 `Authorization: Bearer 토큰` 헤더가 필요하며, 없거나 30일이 지나면 401을 반환합니다.
- 참여하지 않은 프로젝트는 404를 반환합니다.
- 아이디는 영문·숫자·밑줄 4~20자(대소문자 구분 없음), 비밀번호는 8~64자입니다. 로그인을 10번 연속 실패하면 10분 동안 막습니다.
- 프로젝트 수정은 이름·설명을 함께 받으며, 마감일은 유지합니다.
- 마감일 수정은 한국 시간 기준 오늘 또는 미래 날짜만 받으며, 마감 준수 확률이 바뀌면 위험 이력에 남깁니다.
- 작업 수정은 제목·예상 시간을 함께 받으며, 담당자와 진행률 이력은 유지합니다.
- 작업시간은 정수 시간 단위이며, 전체 작업의 예상 시간을 의미합니다.
- `1 ≤ 낙관 시간 ≤ 보통 시간 ≤ 비관 시간 ≤ 100000`을 만족해야 합니다.
- 세 예상 시간이 같은 경우도 허용합니다.
- 담당자는 같은 프로젝트의 팀원만 지정할 수 있습니다.
- 담당자 변경 요청에서 `assigneeId`가 `null`이면 지정을 해제합니다.
- 진행률은 `0~100`의 정수이며 변경할 때마다 이력으로 저장합니다.
- 재작업을 표현하기 위해 진행률 감소도 허용합니다.

### 작업 삭제 기준

- 진행률 이력과 선행·후행 연결이 모두 없는 작업만 삭제할 수 있습니다.
- 진행률이 0%여도 기록이 있으면 `409`를 반환하고 삭제하지 않습니다.
- 없거나 다른 프로젝트에 속한 작업은 `404`를 반환합니다.
- 삭제 성공 시 응답 본문 없이 `204`를 반환합니다.
- 프로젝트·팀원·다른 작업은 유지합니다.

Member는 프로젝트별 참여자이며 로그인 계정(AppUser)과 연결되어 있지 않습니다. 계정은 `project_users`로 볼 수 있는 프로젝트를 정합니다.
프로젝트 소속 검증은 구현했지만, 사용자 인증 및 접근 권한 검사는 구현 전입니다.

</details>
<details>
<summary><strong>백엔드 실행 및 환경변수</strong></summary>

### 준비 사항

- JDK 17
- Supabase 프로젝트와 DB 비밀번호 ([연결 방법](backend/docs/supabase.md))

Maven은 Wrapper를 사용하므로 별도 설치하지 않아도 됩니다.

### 환경변수

`backend/.env.example`을 참고하여 IDE 실행 설정 또는 터미널에 등록합니다.

| 변수 | 기본값 | 설명 |
|---|---|---|
| `SERVER_ADDRESS` | `127.0.0.1` | 서버 접근 주소 |
| `SERVER_PORT` | `PORT` 또는 `8080` | 서버 포트 |
| `DB_URL` | `jdbc:postgresql://localhost:5432/team_jjang_bot` | PostgreSQL 연결 주소 (Supabase Session pooler) |
| `DB_USERNAME` | 없음 · 필수 | DB 계정 |
| `DB_PASSWORD` | 없음 · 필수 | DB 비밀번호 |
| `DB_POOL_SIZE` | `5` | 서버가 동시에 쓰는 최대 DB 연결 수 |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | 허용할 프론트엔드 주소 |

Spring Boot는 `.env` 파일을 자동으로 읽지 않습니다.
IntelliJ에서는 실제 실행할 `TeamJjangApplication` 구성의 **환경 변수**에 등록합니다.

테이블은 서버가 시작될 때 Flyway가 만들며, JPA는 `validate`로 검사만 합니다. 엔티티를 바꾸면 `backend/src/main/resources/db/migration`에 새 SQL 파일을 추가합니다.

### 실행

환경변수 등록 후 실행합니다.

```bash
cd backend
./mvnw spring-boot:run
```

Windows:

```bat
cd backend
mvnw.cmd spring-boot:run
```

- 기본 주소: `http://localhost:8080`
- 상태 확인: `GET /actuator/health`
- 실행용 DB: Supabase(PostgreSQL)
- 테스트용 DB: 별도의 H2 메모리 DB

</details>

<details>
<summary><strong>프론트엔드 실행 및 환경변수</strong></summary>

Node.js 24 LTS와 pnpm 11.19.0을 기준으로 합니다.

```bash
npm install -g pnpm@11.19.0
```

백엔드와 별도 터미널에서 실행합니다.

```bash
cd frontend
pnpm install --frozen-lockfile
cp .env.example .env.local
pnpm dev
```

Windows에서는 `.env.example`을 복사하여 `.env.local`로 저장합니다.

### 환경변수

`frontend/.env.local`에 설정합니다.

```dotenv
VITE_API_BASE_URL=http://localhost:8080
```

- 기본 주소: `http://localhost:5173`
- API 연동을 위해 백엔드도 함께 실행해야 합니다.
- 환경변수 변경 후 개발 서버를 재시작합니다.
- `VITE_` 환경변수는 브라우저에 공개되므로 비밀번호나 비밀키를 넣지 않습니다.

</details>

<details>
<summary><strong>테스트 및 빌드</strong></summary>

### 백엔드

```bash
cd backend
./mvnw clean verify
```

2026-12-23 실행 기준, 테스트 52개(H2 통합 44개, 계산기 단위 8개)가 모두 통과했습니다.

- 프로젝트 생성·조회·수정
- 작업 등록·수정·담당자 변경 및 해제
- 진행률 기록과 이력 유지
- 작업 삭제 및 진행률 이력이 있는 작업의 삭제 제한
- 잘못된 입력과 프로젝트 간 데이터 혼용 방지
- React 요청을 위한 CORS 검사

같은 테스트를 로컬 PostgreSQL 16에서도 실행해 모두 통과했습니다.
실제 Supabase 프로젝트 연결은 아직 확인하지 않았습니다.

### 프론트엔드

```bash
cd frontend
pnpm lint
pnpm test
pnpm build
```

API 통신 테스트는 JSON 요청, 서버 검증 오류, 네트워크 오류 및 요청 취소를 검증합니다.
빌드 결과는 `frontend/dist/`에 생성됩니다.

</details>

<details>
<summary><strong>일정 시뮬레이션</strong></summary>

작업의 3점 예상 시간, 선행 작업, 팀원별 하루 가능 시간으로 일정을 5,000번 모의 계산해 마감 안에 끝난 비율을 구합니다.
결과는 입력한 가정에 따른 추정치이며 실제 성공 확률로 보정된 값이 아닙니다. AI(LLM)는 아직 사용하지 않습니다.

자세한 내용은 [시뮬레이션 계산 기준](backend/docs/simulation.md)를 참고하세요.

</details>

## 협업 규칙

**이슈 생성 → 브랜치 생성 → 구현·테스트 → PR → 리뷰·Merge**

<details>
<summary><strong>커밋 메시지 규칙</strong></summary>

`타입: 변경 내용` 형식으로 작성합니다.
필요하면 `feat(frontend): 프로젝트 생성 화면 추가`처럼 범위를 표시합니다.

| 타입 | 사용 목적 |
|---|---|
| `feat` | 새로운 기능 추가 |
| `fix` | 오류 수정 |
| `refactor` | 기능을 유지하면서 코드 구조 개선 |
| `design` | 화면 디자인·CSS·레이아웃 변경 |
| `test` | 테스트 추가·수정 |
| `docs` | 문서 작성·수정 |
| `style` | 들여쓰기·공백 등 코드 형식 정리 |
| `chore` | 빌드·의존성·개발 도구 설정 |
| `perf` | 성능 개선 |
| `ci` | 자동 빌드·테스트 설정 |
| `revert` | 이전 변경 되돌리기 |

```text
feat: 프로젝트 생성 화면 추가
fix: 다른 프로젝트의 팀원 지정 오류 수정
refactor: 공통 API 요청 로직 분리
design: 프로젝트 카드 모바일 배치 개선
test: 진행률 입력 검증 테스트 추가
docs: README에 협업 규칙 추가
```

- 제목은 한국어로 구체적으로 작성하고 끝에 마침표를 붙이지 않습니다.
- 하나의 커밋에는 하나의 목적에 해당하는 변경을 묶습니다.
- 자세한 설명이 필요하면 한 줄을 띄우고 본문을 작성합니다.
- PR 제목에도 같은 형식을 사용합니다.

</details>

<details>
<summary><strong>이슈 생성 규칙 및 양식</strong></summary>

- 작업 전에 이슈를 생성하고 담당자와 라벨을 지정합니다.
- 하나의 이슈에는 완료 여부를 확인할 수 있는 작업 단위를 담습니다.
- 목적, 작업 내용, 완료 기준을 작성합니다.
- 실제로 확인한 완료 기준만 체크합니다.
- 관련 PR이 병합되기 전까지 이슈를 열어둡니다.

### 제목 예시

- `[Backend] 프로젝트 이름·설명 수정 API 구현`
- `[Frontend] 프로젝트 수정 화면 구현`
- `[Bug] 프로젝트 수정 시 입력 검증 오류 해결`
- `[Docs] README에 협업 규칙 추가`

### 본문 양식

```markdown
## 목적
이 작업이 필요한 이유를 작성합니다.

## 작업 내용
- 구현하거나 변경할 내용을 작성합니다.

## 완료 기준
- [ ] 요구한 동작을 확인했다.
- [ ] 필요한 입력 검증과 오류 처리를 확인했다.
- [ ] 변경에 필요한 테스트 또는 검증을 완료했다.

## 참고
관련 이슈, API 명세, 디자인 링크 등을 작성합니다.
```

</details>

<details>
<summary><strong>브랜치 규칙</strong></summary>

최신 `main`에서 작업 브랜치를 생성합니다.

이름은 `타입/이슈번호-작업내용` 형식으로 작성합니다.
작업 내용은 영문 소문자와 하이픈을 사용합니다.

| 타입 | 예시 |
|---|---|
| `feat` | `feat/4-project-update` |
| `fix` | `fix/7-project-validation` |
| `refactor` | `refactor/8-project-service` |
| `test` | `test/9-project-api` |
| `docs` | `docs/10-workflow-rules` |
| `chore` | `chore/11-mysql-config` |

- 하나의 브랜치에는 해당 이슈와 관련된 변경만 담습니다.
- 비밀번호, 실제 환경변수 파일, 개인 IDE 설정은 커밋하지 않습니다.
- 예시 환경변수 파일에는 실제 비밀번호를 넣지 않습니다.

</details>

<details>
<summary><strong>Pull Request 규칙 및 양식</strong></summary>

작업 브랜치를 Push한 뒤 `main`을 대상으로 PR을 생성합니다.

- 제목은 `타입: 변경 내용` 형식으로 작성합니다.
- 본문에는 변경 내용, 테스트 결과, 관련 이슈를 작성합니다.
- 작업 중 공유가 필요하면 Draft PR을 사용합니다.
- 확인하지 않은 항목은 완료했다고 작성하지 않습니다.
- 화면 변경이 있으면 필요한 스크린샷을 첨부합니다.
- 리뷰어를 지정하고 피드백을 반영합니다.

### 제목 예시

`feat: 프로젝트 이름·설명 수정 API 구현`

### 본문 양식

```markdown
## 변경 내용
- 변경 사항과 필요한 경우 변경 이유를 작성합니다.

## 테스트
- 실행한 테스트와 결과를 작성합니다.
- 수동으로 확인한 동작을 작성합니다.
- 확인하지 못한 부분이 있다면 명시합니다.

## 관련 이슈
Closes #이슈번호

## 리뷰 참고
집중해서 확인할 부분이나 남은 제약사항을 작성합니다.
```

- 이슈 전체 범위를 완료하면 `Closes #이슈번호`를 사용합니다.
- 일부 작업만 포함하면 `Refs #이슈번호`를 사용하고 이슈를 유지합니다.

</details>

<details>
<summary><strong>리뷰 및 Merge 규칙</strong></summary>

### 병합 전 확인

- [ ] 변경 내용과 이슈의 완료 기준을 확인했다.
- [ ] 필요한 테스트·빌드·수동 검증을 통과했다.
- [ ] 비밀번호나 불필요한 파일이 포함되지 않았다.
- [ ] 리뷰어 1명 이상이 승인했다.
- [ ] 수정 요청을 반영하고 관련 논의를 해결했다.
- [ ] 병합 충돌이 없다.

### 병합 방식

기본적으로 **Squash and merge**를 사용합니다.
하나의 PR을 하나의 커밋으로 묶고, 최종 커밋 메시지는 `타입: 변경 내용`으로 작성합니다.

### 병합 후

1. 관련 이슈의 완료 및 종료 여부를 확인합니다.
2. 병합이 끝난 원격 작업 브랜치를 삭제합니다.
3. 로컬에서 `main`으로 이동해 최신 내용을 Pull합니다.
4. 다음 작업은 최신 `main`에서 새 브랜치를 만들어 시작합니다.

</details>
