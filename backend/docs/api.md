# 백엔드 API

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
| 담당자별 작업 조회 | GET | `/api/projects/{projectId}/tasks?assigneeId={memberId}` |
| 미배정 작업 조회 | GET | `/api/projects/{projectId}/tasks?unassigned=true` |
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

## 입력 및 처리 기준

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
- 작업 목록의 담당자 필터와 미배정 필터를 함께 쓰거나, 해당 프로젝트의 팀원이 아닌 담당자를 지정하면 400을 반환합니다.
- 담당자 변경 요청에서 `assigneeId`가 `null`이면 지정을 해제합니다.
- 진행률은 `0~100`의 정수이며 변경할 때마다 이력으로 저장합니다.
- 재작업을 표현하기 위해 진행률 감소도 허용합니다.

## 작업 삭제 기준

- 진행률 이력과 선행·후행 연결이 모두 없는 작업만 삭제할 수 있습니다.
- 진행률이 0%여도 기록이 있으면 `409`를 반환하고 삭제하지 않습니다.
- 없거나 다른 프로젝트에 속한 작업은 `404`를 반환합니다.
- 삭제 성공 시 응답 본문 없이 `204`를 반환합니다.
- 프로젝트·팀원·다른 작업은 유지합니다.

Member는 프로젝트별 참여자이며 로그인 계정(AppUser)과 연결되어 있지 않습니다. 계정은 `project_users`로 볼 수 있는 프로젝트를 정합니다.
