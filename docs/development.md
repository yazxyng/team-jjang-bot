# 개발 가이드

실행, 환경 변수, 테스트 방법과 구현 현황을 정리한 문서입니다.

## 프로젝트 구조

```text
team-jjang-bot/
├── backend/
│   ├── src/main/java/com/teamjjang/
│   │   ├── common/       # 공통 오류 처리
│   │   ├── config/       # CORS 설정
│   │   ├── auth/         # 회원가입, 로그인, 접근 검사
│   │   ├── project/      # 프로젝트, 초대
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

## 백엔드 실행 및 환경변수

### 준비 사항

- JDK 17
- Supabase 프로젝트와 DB 비밀번호 ([연결 방법](../backend/docs/supabase.md))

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

## 프론트엔드 실행 및 환경변수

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

## 테스트 및 빌드

### 백엔드

```bash
cd backend
./mvnw clean verify
```

2026-12-23 실행 기준, 테스트 54개(H2 통합 46개, 계산기 단위 8개)가 모두 통과했습니다.

- 프로젝트 생성·조회·수정
- 작업 등록·수정·담당자 변경 및 해제
- 진행률 기록과 이력 유지
- 작업 삭제 및 진행률 이력이 있는 작업의 삭제 제한
- 잘못된 입력과 프로젝트 간 데이터 혼용 방지
- React 요청을 위한 CORS 검사

같은 테스트를 로컬 PostgreSQL 16에서도 실행해 모두 통과했습니다.
배포한 백엔드가 Supabase에 연결해 테이블을 만드는 것까지 확인했습니다.

### 프론트엔드

```bash
cd frontend
pnpm lint
pnpm test
pnpm build
```

API 통신 테스트는 JSON 요청, 서버 검증 오류, 네트워크 오류 및 요청 취소를 검증합니다.
빌드 결과는 `frontend/dist/`에 생성됩니다.

## 백엔드 구현 상태

- [x] Spring Boot 기본 구조 구성
- [x] Project, Member, Task, TaskProgress 도메인 구현
- [x] Supabase(PostgreSQL) 연결 설정과 Flyway 마이그레이션
- [x] 프로젝트 생성 및 목록·상세 조회 API
- [x] 프로젝트 이름·설명 수정 API
- [x] 프로젝트별 팀원 등록·조회 API
- [x] 프로젝트별 작업 등록·조회 API
- [x] 작업 제목·3점 예상 시간 수정 API
- [x] 작업 담당자 변경 및 지정 해제 API
- [x] 작업 목록의 담당자별·미배정 필터 API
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

## 프론트엔드 구현 상태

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
