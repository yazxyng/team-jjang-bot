# Supabase 연결

Supabase는 PostgreSQL 데이터베이스로만 사용합니다. API와 계산은 그대로 Spring Boot가 처리하며, 프론트엔드는 Supabase에 직접 접속하지 않습니다.

## 연결 준비

1. Supabase에서 프로젝트를 만들고 DB 비밀번호를 보관합니다. 멈춘(Paused) 프로젝트는 먼저 다시 켭니다.
2. 프로젝트 위쪽의 **Connect**를 누르고 **Session pooler**(포트 `5432`)의 주소를 확인합니다.
3. 아래 값을 IntelliJ 실행 구성이나 배포 서비스의 환경 변수에 입력합니다.

```dotenv
DB_URL=jdbc:postgresql://aws-X-지역.pooler.supabase.com:5432/postgres?sslmode=require
DB_USERNAME=postgres.프로젝트_ID
DB_PASSWORD=DB_비밀번호
```

- 주소와 계정은 Connect 화면에 나온 값을 그대로 씁니다. `DB_URL`은 `jdbc:postgresql://`로 시작하고 비밀번호를 넣지 않습니다.
- `sslmode=require`를 빼면 암호화되지 않은 연결로 바뀔 수 있으니 꼭 붙입니다.
- Transaction pooler(포트 `6543`)는 JPA가 쓰는 prepared statement를 지원하지 않아 사용할 수 없습니다.
- Direct connection은 IPv6 주소라서 IPv4만 되는 네트워크에서는 연결되지 않습니다.
- 비밀번호는 채팅이나 Git에 올리지 않습니다.

## 테이블 관리

서버가 시작될 때 Flyway가 `src/main/resources/db/migration`의 SQL을 순서대로 실행해 테이블을 만듭니다. 직접 만들 필요는 없습니다. JPA는 테이블이 코드와 맞는지 검사만 합니다(`ddl-auto=validate`).

- 엔티티에 컬럼을 추가하면 `V2__add_something.sql`처럼 새 파일도 추가합니다.
- 이미 적용된 파일을 고치면 서버가 시작되지 않습니다.
- 테이블은 `public`이 아닌 `team_jjang` 스키마에 있습니다. Supabase의 Table Editor에서는 스키마를 `team_jjang`으로 바꿔야 보입니다.
- `public`은 Supabase가 외부 API로 공개하는 스키마입니다. `team_jjang`을 Data API의 공개 스키마(Exposed schemas)에 추가하지 않습니다.

기존 로컬 MySQL의 데이터는 자동으로 옮겨지지 않습니다.

## 배포할 때 필요한 값

| 변수 | 위치 | 값 |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | 백엔드 | 위와 같음 |
| `SERVER_ADDRESS` | 백엔드 | `0.0.0.0` |
| `SERVER_PORT` | 백엔드 | 배포 서비스가 정한 포트 |
| `CORS_ALLOWED_ORIGINS` | 백엔드 | 배포한 프론트엔드 주소 |
| `VITE_API_BASE_URL` | 프론트엔드 빌드 | 배포한 백엔드 주소 |

로그인 기능이 아직 없어, 주소를 아는 사람은 누구나 모든 프로젝트를 보고 고칠 수 있습니다.

## 테스트

`./mvnw clean verify`는 메모리 H2를 PostgreSQL 호환 모드로 사용하므로 Supabase 계정 없이 실행할 수 있습니다. 같은 마이그레이션 SQL도 함께 검사합니다. 실제 Supabase 연결은 서버를 켠 뒤 `/actuator/health`와 프로젝트 생성·조회로 확인합니다.
