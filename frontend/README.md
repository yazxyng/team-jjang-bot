# 팀장봇 프론트엔드

React + JavaScript + Vite 기본 구조입니다. React Router로 화면을 나누고 브라우저 fetch로 기존 Spring Boot API를 호출합니다. 전역 상태 관리나 별도 UI 라이브러리는 도입하지 않았습니다. 글꼴은 Pretendard를 쓰며, 화면에 필요한 조각만 내려받습니다.

## 실행

Node.js 24 LTS와 pnpm 11.19.0을 기준으로 합니다. `.nvmrc`를 제공하며, [Vite 공식 실행 조건](https://vite.dev/guide/)에 맞는 Node가 필요합니다.

```bash
# 저장소 루트에서
cd frontend
pnpm install --frozen-lockfile
cp .env.example .env.local
pnpm dev
```

pnpm이 없으면 Node 설치 후 `npm install -g pnpm@11.19.0`으로 설치합니다.

별도 터미널에서 백엔드를 실행하세요.

```bash
cd backend
./mvnw spring-boot:run
```

브라우저에서 `http://localhost:5173`을 엽니다. 포트가 사용 중이면 임의 포트로 바꾸지 않고 종료하므로 기존 프로세스를 종료하거나 CORS와 포트를 함께 수정하세요.

## 환경변수

```dotenv
VITE_API_BASE_URL=http://localhost:8080
```

- URL은 `/api`를 제외한 서버 주소입니다. 끝의 `/`는 자동 제거합니다.
- Vite는 `.env.local`을 읽습니다. 수정 후 개발 서버를 재시작하세요.
- `VITE_` 변수는 브라우저에 공개됩니다. 비밀번호나 API 비밀키를 넣지 마세요.
- 기본 백엔드 CORS는 `http://localhost:5173`을 허용합니다.

## 디렉터리

```text
src/
  app/router.jsx          경로와 데이터 loader
  pages/                  화면
  components/             레이아웃, 공통 입력·표시 요소
  features/               도메인별 API (projects, members, tasks, progress, plan, risk)
  lib/http.js             공통 fetch 및 ProblemDetail 오류 처리
  lib/useMutation.js      서버 변경 요청 후 화면 데이터 다시 불러오기
  lib/useMe.js            "내 작업"에 쓰는 내 이름 (이 브라우저에만 저장)
  lib/labels.js           화면 문구와 날짜 표시
  styles/global.css       전체 스타일과 모바일 대응
```

## 현재 화면

| 경로 | 기능 |
|---|---|
| `/login`, `/signup` | 로그인, 회원가입 (가입하면 등록 화면으로 이동) |
| `/join/:code` | 초대받은 프로젝트에 참여 |
| `/projects` | 프로젝트 목록 |
| `/projects/new` | 프로젝트·팀원 등록과 자동 배정 |
| `/projects/:projectId` | 마감 준수 확률과 작업 일정 |
| `…/assignment` | 역할 배정 결과, 팀원 추가·수정 |
| `…/tasks/new`, `…/tasks/:taskId` | 작업 추가, 진행 업데이트, 담당자·선행 작업 변경 |
| `…/rescue` | 대안 비교와 적용 |
| `…/history` | 확률 변화 이력 |
| `…/today` | 오늘의 작업 추천 |
| `…/signals` | 팀 신호 |

모바일 시안(393px)을 기준으로 만들었고, PC에서는 같은 화면을 가운데에 보여 줍니다. 상단 메뉴와 하단 탭은 없으며, 일정 화면의 종 아이콘·아래 버튼·"더 보기"로 다른 화면에 이동합니다.

실제 백엔드 응답만 표시합니다. 인증은 아직 없어 주소를 아는 사람은 누구나 볼 수 있습니다. 진행률 응답의 `recordedAt`은 UTC ISO 문자열이고 프로젝트 마감일은 `YYYY-MM-DD` 문자열입니다.

## 검증 및 빌드

```bash
pnpm lint
pnpm test
pnpm build
pnpm preview
```

`build`는 Vite로 `dist/`를 생성합니다. 컴포넌트는 `.jsx`, 일반 로직과 API는 `.js`로 작성합니다. `preview`는 빌드 확인용이며 기본 4173 포트를 사용하므로 API 연결 확인 시 백엔드 `CORS_ALLOWED_ORIGINS`에 `http://localhost:4173`을 추가하세요. 테스트는 공통 API 통신의 JSON 전송, 서버 오류, 네트워크 오류와 요청 취소를 검증합니다.

배포 시 `VITE_API_BASE_URL`을 빌드 전에 설정하고, 호스팅 서버에서 존재하지 않는 파일 경로를 `index.html`로 연결하는 SPA fallback을 설정해야 상세 URL 새로고침이 동작합니다. 현재 백엔드는 로컬 개발용이며 공개 배포 전에 인증/인가와 운영 설정이 필요합니다.
