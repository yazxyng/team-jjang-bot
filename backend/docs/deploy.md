# 배포

| 구분 | 서비스 | 설정 파일 |
|---|---|---|
| 프론트엔드 | Vercel | `frontend/vercel.json` |
| 백엔드 | Render (Docker) | `render.yaml`, `backend/Dockerfile` |
| DB | Supabase | [연결 방법](supabase.md) |

서로의 주소가 필요하므로 백엔드 → 프론트엔드 → 백엔드 CORS 순서로 진행합니다.

## 1. 백엔드 (Render)

1. **New → Blueprint**에서 이 저장소를 고릅니다.
2. 환경 변수를 입력합니다. 비밀번호는 Render 화면에만 입력합니다.

| 변수 | 값 |
|---|---|
| `DB_URL` | `jdbc:postgresql://Session_pooler_host:5432/postgres?sslmode=require` |
| `DB_USERNAME` | `postgres.프로젝트_ID` |
| `DB_PASSWORD` | Supabase DB 비밀번호 |
| `CORS_ALLOWED_ORIGINS` | 우선 `http://localhost:5173` |

3. 배포가 끝나면 `https://백엔드_주소/actuator/health`에서 `"status":"UP"`을 확인합니다.

## 2. 프론트엔드 (Vercel)

1. **Add New → Project**에서 이 저장소를 고릅니다.
2. **Root Directory**를 `frontend`로 바꿉니다.
3. 환경 변수 `VITE_API_BASE_URL`에 백엔드 주소를 넣고 배포합니다. 나중에 값을 바꾸면 다시 배포해야 반영됩니다.

## 3. 연결

Render의 `CORS_ALLOWED_ORIGINS`를 프론트엔드 주소로 바꾸고 다시 배포합니다. 여러 개면 쉼표로 구분합니다.

## 알아 둘 점

- Render 무료 서버는 15분 동안 요청이 없으면 잠듭니다. 같은 조건(CPU 0.1개, 메모리 512MB)으로 로컬에서 재 보니 켜지는 데 약 1분 45초가 걸렸습니다. 그동안 화면에 "서버를 켜고 있어요" 안내가 나오며, 시연 전에는 미리 접속해 둡니다.
- 서버가 잠든 동안에는 매일 0시 5분의 위험도 재계산이 실행되지 않습니다.
- `main`에 병합하면 자동으로 다시 배포됩니다.
