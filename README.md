<div align="center">

<img src="docs/images/cover.png" alt="팀장봇" width="100%">

<br><br>

<h3>팀 프로젝트가 틀어지는 순간, 다시 세워주는 AI 팀장</h3>

마감 직전이 아니라, **위기가 시작되는 순간** 알려줍니다.

<br>

![React](https://img.shields.io/badge/React_19-141A16?style=flat-square&logo=react)
![Vite](https://img.shields.io/badge/Vite-141A16?style=flat-square&logo=vite)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4-141A16?style=flat-square&logo=springboot)
![Java](https://img.shields.io/badge/Java_17-141A16?style=flat-square&logo=openjdk)
![Supabase](https://img.shields.io/badge/Supabase-141A16?style=flat-square&logo=supabase)

[화면 보기](#-화면) · [작동 방식](#-이렇게-작동해요) · [시작하기](#-시작하기) · [협업 규칙](CONTRIBUTING.md)

</div>

<br>

## 💬 왜 만들었나요?

조별과제도 공모전도 계획대로 되지 않습니다. 진짜 문제는 계획이 없어서가 아니라, 계획이 틀어진 순간 **"이제 어떻게 해야 하지?"** 에 답해주는 사람이 없다는 것입니다.

조별과제·공모전 경험이 있는 고등학생·대학생 5명을 인터뷰했습니다.

> **"팀원이 갑자기 잠수 타서 마감 직전에 저 혼자 다 했어요."**<br>
> 이상 신호가 있으면 미리 알려줬으면 좋겠어요. — 17세

> **"역할을 누가 정했는지도 모르게 한 명한테 다 몰렸어요."**<br>
> 한쪽으로 쏠리기 전에 미리 나눠줬으면 좋겠어요. — 21세

> **"일정이 밀리고 있다는 걸 발표 전날에야 알았어요."**<br>
> 늦기 전에 위험 신호부터 받고 싶어요. — 17세

<br>

## 💡 이렇게 작동해요

| 단계 | 하는 일 | 설명 |
|:---:|---|---|
| 📖 **PLAN** | 등록·역할배정 | 프로젝트를 등록하면 역할과 일정을 자동으로 배정해요 |
| 📊 **SIMULATE** | 완주 확률 계산 | 5,000번 모의 계산해 마감을 지킬 확률을 구해요 |
| 📈 **TRACK** | 진행 업데이트 | 매일의 진행 상황을 가볍게 기록해요 |
| ⚠️ **RISK** | 위험 감지 | 확률이 떨어지면 일정 화면에서 바로 보여줘요 |
| 🛟 **RESCUE** | 구조 대안 제시 | 병목을 푸는 구체적인 방법을 확률과 함께 제안해요 |
| ✅ **APPLY** | 계획 재적용 | 선택한 방법으로 계획을 다시 세워요 |

<br>

## 📱 화면

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/register.png" alt="프로젝트 등록 화면"><br><b>프로젝트 등록</b><br><sub>선호 역할과 자신감을 적으면<br>자동으로 배정돼요</sub></td>
    <td align="center" width="33%"><img src="docs/images/schedule.png" alt="일정 화면"><br><b>일정</b><br><sub>마감 준수 확률과<br>작업 일정을 한눈에 봐요</sub></td>
    <td align="center" width="33%"><img src="docs/images/rescue.png" alt="RESCUE 화면"><br><b>RESCUE</b><br><sub>위험해지면 확률을 높이는<br>방법을 골라 적용해요</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/today.png" alt="오늘의 작업 화면"><br><b>오늘의 작업</b><br><sub>지금 하면 가장 도움 되는<br>작업을 추천해요</sub></td>
    <td align="center"><img src="docs/images/history.png" alt="Risk History 화면"><br><b>Risk History</b><br><sub>확률이 언제, 왜 바뀌었는지<br>남겨 둬요</sub></td>
    <td align="center"><img src="docs/images/signals.png" alt="팀 신호 화면"><br><b>팀 신호</b><br><sub>번아웃·무임승차·고립을<br>일찍 알아채요</sub></td>
  </tr>
</table>

<br>

## 🎯 누구에게 필요한가요?

| 주요 고객 | 기대 효과 |
|---|---|
| 고등학생·대학생 팀 프로젝트 | 팀 프로젝트 완주율 향상 |
| 공모전 준비팀 | 위험 신호 조기 감지 |
| 조별과제 팀 | 무임승차·번아웃 초기 발견 |

<br>

## 🛠 기술 스택

```mermaid
flowchart LR
    U([사용자]) --> F["React<br/>Vercel"]
    F -- "REST API" --> B["Spring Boot<br/>Render"]
    B --> S["일정 시뮬레이터<br/>순수 Java"]
    B -- "JPA" --> D[("PostgreSQL<br/>Supabase")]
```

| 구분 | 기술 |
|---|---|
| Frontend | JavaScript, React, React Router, Vite, pnpm |
| Backend | Java 17, Spring Boot, Spring Data JPA, Maven |
| Database | Supabase (PostgreSQL), Flyway |
| Deploy | Vercel, Render (Docker) |
| Test | JUnit, H2, Vitest, Oxlint |

확률은 작업별 예상 시간, 작업 순서, 팀원별 하루 가능 시간으로 구한 **추정치**입니다. 생성형 AI(LLM)는 아직 사용하지 않습니다. 자세한 내용은 [시뮬레이션 계산 기준](backend/docs/simulation.md)에 있습니다.

<br>

## 🚀 시작하기

JDK 17, Node.js 24, pnpm 11.19.0, Supabase 프로젝트가 필요합니다. 환경 변수 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`는 [Supabase 연결 방법](backend/docs/supabase.md)을 보고 먼저 등록합니다.

```bash
# 백엔드 (http://localhost:8080)
cd backend
./mvnw spring-boot:run
```

```bash
# 프론트엔드 (http://localhost:5173), 새 터미널에서 실행
cd frontend
pnpm install
pnpm dev
```

<br>

## 🗺 개발 현황

- [x] 회원가입·로그인, 팀원 초대 링크
- [x] 역할 자동 배정, 일정 시뮬레이션
- [x] 진행 기록, 위험 이력, RESCUE 제안·적용
- [x] 오늘의 작업 추천, 팀 신호
- [ ] 이메일·웹 푸시 알림
- [ ] 팀장·지도교사용 대시보드
- [ ] AI 작업 분해

<br>

## 📚 문서

| 문서 | 내용 |
|---|---|
| [협업 규칙](CONTRIBUTING.md) | 이슈, 브랜치, 커밋, PR, 리뷰 규칙 |
| [개발 가이드](docs/development.md) | 프로젝트 구조, 실행, 테스트, 상세 구현 현황 |
| [백엔드 API](backend/docs/api.md) | API 목록과 입력 기준 |
| [시뮬레이션 계산 기준](backend/docs/simulation.md) | 확률 계산 방법과 가정 |
| [Supabase 연결](backend/docs/supabase.md) | DB 연결과 테이블 관리 |
| [배포](backend/docs/deploy.md) | Vercel, Render 배포 순서 |
| [프론트엔드](frontend/README.md) | 화면 경로와 폴더 구조 |
