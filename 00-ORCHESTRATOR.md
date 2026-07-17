# 00-ORCHESTRATOR: Vibe Coding Master Plan

> **Agent Instructions:**
> You are ONE coding agent executing this plan sequentially. **DO NOT SKIP PHASES.**
> **Recommended runtime:** this package is designed to complete reliably on Claude Sonnet / GPT-4-class (or stronger) agents; lighter models will need noticeably more STOP interventions.
> For each task, if a `Target Skill` is assigned (not `none`), read that file from the `skills/` directory before writing code.
> Write durable intermediate artifacts to `_workspace/` and re-read them (and the relevant spec file) at the start of each phase — do not trust memory.
> After each phase: run its Verify step, loop fixes until green (max 3), then STOP and wait for the user's confirmation.
> **Never push during the build:** no `git push` or any remote upload until the Final Phase's SHIP_TO_HARNESS step — commits stay local until then.
> **Database writes (only if the plan has a database):** before EVERY migration/seed run the target must be local (`localhost`/`127.0.0.1`/a service from this project's own docker-compose) — anything else: STOP and ask the user first. Seed idempotently per entity (skip a table/collection that already has rows — NOT the whole database, or later phases would never seed).
> **Screens (only if the design has frontend screens):** every screen ships wired to the real BE API — no mock or hardcoded data left on the primary path. The Integration phase's Verify must drive one primary user flow through the real FE against the running BE (FE → BE → DB when one exists) and record the commands + observed results in its STOP report.
> **Resuming after an interruption?** Read `IMPLEMENTATION-CHECKLIST.md` and `_workspace/` first to see what is already done, then continue from the first unchecked item — do not start over.

## Project Size: Large
**Rationale:** 11개의 애그리게이트와 9개의 바운디드 컨텍스트, 37개의 API 및 16개의 화면을 포함하여 복잡도가 높습니다.

## Phase 1: Foundation
- [ ] Task 1.1: 프로젝트 초기 구조 설정. `FE/` 및 `BE/` 루트 디렉토리를 생성하고, `git init -b main`으로 Git 저장소를 초기화하며, `node_modules/`, 빌드 아티팩트, `.env` 파일 등을 제외하는 `.gitignore` 파일을 생성합니다. (Target Skill: `core/git-git-workflow.md`)
- [ ] Task 1.2: DDD 명세에 따라 도메인 모델(엔티티)을 정의하고, 스키마를 `_workspace/db_schema.json`에 저장합니다. (Target Skill: `db/er-er-modeling.md`, `db/snake_case-db-common-conventions.md`)
- [ ] Task 1.3: 데이터베이스 설정. 기존 데이터베이스 존재 여부를 먼저 감지합니다. 발견되지 않으면, `docker-compose.dev.yml`을 통해 PostgreSQL 및 Redis를 설정하고 `.env.example` 파일을 생성합니다. Flyway를 사용하여 초기 스키마 마이그레이션을 적용합니다. (Target Skill: `devops/container-docker-containerization.md`, `db/flyway-db-migration-flyway.md`)
- [ ] Task 1.4: 모든 백엔드 서비스(Spring Boot)의 기본 프로젝트 구조 및 설정을 초기화합니다. (Target Skill: `backEnd/MVC-architecture-layering.md`)
- [ ] Task 1.5: 모바일 웹 프론트엔드(Vue.js)의 기본 프로젝트 구조 및 설정을 초기화합니다. (Target Skill: none)
- [ ] Task 1.6: 모바일 앱 프론트엔드(Native iOS/Android)의 기본 프로젝트 구조 및 설정을 초기화합니다. (Target Skill: `mobile/build.gradle-project-structure.md`)
- [ ] Verify 1: 모든 프로젝트 빌드 및 린트 검사를 수행합니다. 데이터베이스 연결을 확인하고 초기 마이그레이션이 성공적으로 적용되었는지 검증합니다. → fix-loop (최대 3회) → adversarial self-review → commit (`git add -A && git commit`) → **STOP for user confirmation**

## Phase 2: 사용자 인증 및 역할 관리 (사용자 컨텍스트)
- [ ] Task 2.1: 사용자 인증 서비스(BE)를 구현합니다: 소셜 로그인(Google/Kakao) API, JWT 토큰 발급 및 갱신 로직. (Target Skill: `backEnd/RestController-spring-boot-rest.md`, `security/spring-security-security-backend.md`, `security/jwt-jwt-refresh-rotation.md`)
- [ ] Task 2.2: User, AuthToken 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/soft-delete-soft-delete-audit.md`)
- [ ] Task 2.3: 모바일 앱/웹 프론트엔드(FE)에 로그인/가입 화면을 구현하고 백엔드 API와 연동합니다. (Target Skill: `mobile/social-login-auth-social-login.md`, `frontEnd/routing-routing-auth.md`, `frontEnd/http-client-api-standard.md`)
- [ ] Task 2.4: 사용자 역할 선택 API 및 관련 화면을 구현합니다. (Target Skill: `backEnd/validation-validation-bean.md`)
- [ ] Verify 2: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 인증 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 사용자를 시드하고, FE를 통해 로그인하여 토큰 발급 및 유효성을 확인합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 3: 펫 관리 (사용자 컨텍스트)
- [ ] Task 3.1: 펫 관리 서비스(BE)를 구현합니다: 펫 프로필 등록/수정 API. (Target Skill: `backEnd/RestController-spring-boot-rest.md`)
- [ ] Task 3.2: Pet 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/er-er-modeling.md`)
- [ ] Task 3.3: 보호자/시터 대시보드 조회 API를 구현합니다. (Target Skill: `backEnd/pagination-pagination-filtering.md`)
- [ ] Task 3.4: 모바일 앱/웹 프론트엔드(FE)에 마이 펫, 보호자/시터 메인 화면을 구현하고 백엔드 API와 연동합니다. (Target Skill: `frontEnd/vuetify-ui-vuetify.md`, `mobile/ViewModel-mobile-state-management.md`)
- [ ] Verify 3: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 펫 관리 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 펫 데이터를 시드하고, FE를 통해 펫 데이터를 조회합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 4: 시터 프로필 및 검색 (시터 관리 컨텍스트)
- [ ] Task 4.1: 시터 관리 서비스(BE)를 구현합니다: Sitter 엔티티 및 레포지토리, 시터 검색 및 프로필 조회 API. (Target Skill: `backEnd/RestController-spring-boot-rest.md`)
- [ ] Task 4.2: 모바일 앱/웹 프론트엔드(FE)에 시터 검색, 시터 프로필 상세 화면을 구현하고 백엔드 API와 연동합니다. (Target Skill: `frontEnd/server-state-server-state.md`, `mobile/NavController-navigation-routing.md`)
- [ ] Verify 4: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 시터 검색 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 시터 데이터를 시드하고, FE를 통해 시터를 검색하고 프로필을 조회합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 5: 시터 등록 및 심사 (시터 관리 컨텍스트)
- [ ] Task 5.1: 시터 관리 서비스(BE)를 구현합니다: 시터 등록 신청 및 시터 심사 상태 변경 API. (Target Skill: `backEnd/validation-validation-bean.md`)
- [ ] Task 5.2: 모바일 앱/웹 프론트엔드(FE)에 시터 등록 및 심사 화면을 구현하고 백엔드 API와 연동합니다. (Target Skill: `frontEnd/file.size-file-upload.md`)
- [ ] Verify 5: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 시터 등록/심사 관련 단위/통합 테스트를 작성 및 통과시킵니다. FE를 통해 시터 등록을 신청하고, 백엔드에서 심사 상태를 변경하는 시나리오를 테스트합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 6: 돌봄 일정 및 예약 (돌봄 예약 컨텍스트)
- [ ] Task 6.1: 돌봄 일정 서비스(BE)를 구현합니다: 돌봄 일정 등록 API. (Target Skill: `backEnd/RestController-spring-boot-rest.md`)
- [ ] Task 6.2: 돌봄 예약 서비스(BE)를 구현합니다: 돌봄 신청 및 돌봄 매칭 확정 API. (Target Skill: none)
- [ ] Task 6.3: CareSchedule, CareBooking 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/soft-delete-soft-delete-audit.md`)
- [ ] Task 6.4: 모바일 앱/웹 프론트엔드(FE)에 돌봄 일정, 돌봄 신청, 돌봄 상세 화면을 구현하고 백엔드 API와 연동합니다. (Target Skill: none)
- [ ] Verify 6: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 돌봄 예약 흐름 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 데이터를 시드하고, FE를 통해 돌봄 신청 및 매칭 확정 과정을 테스트합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 7: 사전 미팅 및 정기 돌봄 (돌봄 예약 컨텍스트)
- [ ] Task 7.1: 돌봄 예약 서비스(BE)를 구현합니다: 사전 미팅 예약/상태 변경, 정기 돌봄 서비스 신청, 정기 돌봄 회차 건너뛰기 API. (Target Skill: none)
- [ ] Task 7.2: PreMeeting, RecurringCareBooking, RecurringCareBookingSession 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/er-er-modeling.md`)
- [ ] Task 7.3: 모바일 앱/웹 프론트엔드(FE)에 사전 미팅 예약, 정기 돌봄 설정 화면을 구현하고 백엔드 API와 연동합니다. (Target Skill: none)
- [ ] Verify 7: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 사전 미팅 및 정기 돌봄 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 데이터를 시드하고, FE를 통해 관련 흐름을 테스트합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 8: 돌봄 진행 및 일지 (돌봄 진행 컨텍스트)
- [ ] Task 8.1: 돌봄 진행 서비스(BE)를 구현합니다: 돌봄일지 작성 API. (Target Skill: `backEnd/RestController-spring-boot-rest.md`)
- [ ] Task 8.2: DailyLog 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/er-er-modeling.md`)
- [ ] Task 8.3: 모바일 앱/웹 프론트엔드(FE)의 돌봄 상세 화면 내 돌봄일지 작성/조회 기능을 구현하고 백엔드 API와 연동합니다. (Target Skill: `frontEnd/file.size-file-upload.md`)
- [ ] Verify 8: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 돌봄일지 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 데이터를 시드하고, FE를 통해 돌봄일지를 작성하고 조회합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 9: 돌봄 체크인/체크아웃 및 산책 기록 (돌봄 진행 컨텍스트)
- [ ] Task 9.1: 돌봄 진행 서비스(BE)를 구현합니다: 돌봄 체크인/체크아웃 API, 산책 경로 기록 시작/종료 API, 산책 경로 조회 API. (Target Skill: `db/postgis-postgis-spatial-data.md`)
- [ ] Task 9.2: CheckinCheckoutRecord, WalkRecord, WalkPathPoint 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/er-er-modeling.md`)
- [ ] Task 9.3: 모바일 앱 프론트엔드(FE)에 체크인/체크아웃, 산책 기록 시작/종료, 산책 경로 조회 기능을 구현하고 백엔드 API와 연동합니다. (Target Skill: `mobile/ForegroundService-foreground-service-android.md`, `mobile/ActivityCompat-permissions-privacy.md`)
- [ ] Verify 9: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 체크인/체크아웃 및 산책 기록 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 데이터를 시드하고, FE를 통해 체크인/체크아웃 및 산책 기록 시나리오를 시뮬레이션합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 10: 결제 및 정산 (결제 정산 컨텍스트)
- [ ] Task 10.1: 결제 정산 서비스(BE)를 구현합니다: 돌봄비 결제, 돌봄비 정산, 일일 돌봄 요약 카드 발송 시간 변경 API. (Target Skill: `security/pii-privacy-pii.md`)
- [ ] Task 10.2: 돌봄 예약 서비스(BE)를 구현합니다: 돌봄 취소 API. (Target Skill: `backEnd/queue-background-job.md`)
- [ ] Task 10.3: Payment, Refund, Settlement 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/soft-delete-soft-delete-audit.md`)
- [ ] Task 10.4: 모바일 앱/웹 프론트엔드(FE)에 결제 화면을 구현하고 백엔드 API와 연동합니다. (Target Skill: none)
- [ ] Verify 10: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 결제/정산 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 데이터를 시드하고, FE를 통해 결제 과정을 완료합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 11: 분쟁 접수 및 처리 (분쟁 관리 컨텍스트)
- [ ] Task 11.1: 돌봄 진행 서비스(BE)를 구현합니다: 분쟁 접수 API. (Target Skill: `backEnd/RestController-spring-boot-rest.md`)
- [ ] Task 11.2: 분쟁 관리 서비스(BE)를 구현합니다: 분쟁 상태 변경 API. (Target Skill: `security/audit_log-audit-logging.md`)
- [ ] Task 11.3: Dispute 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/er-er-modeling.md`)
- [ ] Task 11.4: 모바일 앱/웹 프론트엔드(FE)에 분쟁 접수 기능을 구현하고 백엔드 API와 연동합니다. (Target Skill: none)
- [ ] Verify 11: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 분쟁 관리 관련 단위/통합 테스트를 작성 및 통과시킵니다. 테스트용 데이터를 시드하고, FE를 통해 분쟁을 접수합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 12: 알림 시스템 (알림 컨텍스트)
- [ ] Task 12.1: 알림 워커(BE)를 구현합니다: 이벤트 리스너 및 알림(이메일, 푸시, 웹소켓) 발송 로직. (Target Skill: `backEnd/email-email-notification.md`, `backEnd/websocket-websocket-realtime.md`)
- [ ] Task 12.2: Notification 엔티티 및 관련 레포지토리를 구현합니다. (Target Skill: `db/er-er-modeling.md`)
- [ ] Task 12.3: 백엔드 서비스 간 알림 이벤트 발행/구독 연동을 설정합니다. (Target Skill: `backEnd/queue-background-job.md`)
- [ ] Task 12.4: 모바일 앱/웹 프론트엔드(FE)에 실시간 알림 수신 및 표시 기능을 구현합니다. (Target Skill: `frontEnd/WebSocket-realtime-client.md`, `mobile/FCM-push-notifications.md`)
- [ ] Verify 12: 백엔드 및 프론트엔드 프로젝트를 빌드하고, 알림 흐름 관련 단위/통합 테스트를 작성 및 통과시킵니다. 특정 이벤트를 시뮬레이션하고, FE를 통해 알림이 성공적으로 전달되는지 확인합니다. → fix-loop (최대 3회) → adversarial self-review → commit → **STOP**

## Phase 13: Integration & Cross-Cutting Concerns
- [ ] Task 13.1: 모든 백엔드 서비스 간의 REST/HTTP 통신 및 이벤트 기반 통신을 최종적으로 연동하고, 회복탄력성 패턴을 적용합니다. (Target Skill: `core/error-handling-error-handling-resilience.md`)
- [ ] Task 13.2: 공통 에러 처리, 구조화된 로깅, 메트릭 기반 모니터링 시스템을 구축합니다. (Target Skill: `backEnd/structured-logging-logging-observability.md`, `devops/metrics-observability.md`, `frontEnd/error-monitoring-error-monitoring.md`)
- [ ] Task 13.3: CI/CD 파이프라인의 초기 설정을 구성하고, 컨테이너화 표준을 적용합니다. (Target Skill: `devops/CI-ci-cd-pipeline.md`, `devops/container-docker-containerization.md`)
- [ ] Task 13.4: OWASP Top 10 가이드라인, PII 관리, 전송 보안(HTTPS) 등 전반적인 보안을 강화합니다. (Target Skill: `security/sanitize-owasp-top10.md`, `security/pii-privacy-pii.md`, `security/HTTPS-transport-security.md`)
- [ ] Verify 13: 모든 백엔드 서비스와 프론트엔드를 함께 시작합니다. FE를 통해 하나의 주요 사용자 흐름(예: 시터 등록 → 보호자가 시터 예약 → 시터 수락 → 결제 → 돌봄일지 작성 → 후기 작성)을 처음부터 끝까지 실행하고, 데이터 영속성 및 서비스 간 통신을 확인합니다. 실행된 명령과 관찰된 결과를 STOP 보고서에 기록합니다. → fix-loop (최대 3회) → **STOP**

## Final Phase: Full-Coverage Audit Loop
- [ ] `IMPLEMENTATION-CHECKLIST.md` 파일을 엽니다. 모든 항목에 대해 실제 코드에서 구현되었는지 확인하고, `- [x]`로 표시한 후 `←구현위치:` 뒤에 실제 파일 경로를 작성합니다.
- [ ] 실제 파일 경로가 없는 항목은 구현되지 않은 것으로 간주합니다. 해당 항목을 구현한 후, 이 감사 과정을 처음부터 다시 실행합니다.
- [ ] **100%의 항목이 확인될 때까지 반복합니다.** 최종 감사 결과(예: `N/N ✅`, 여기서 N은 총 항목 수)와 확인된 목록만을 보고하여 완료를 선언합니다.
- [ ] 100% 완료 후: `SHIP_TO_HARNESS.md` 파일을 열고 그 절차를 **직접** 실행합니다. (Git 설정, GitHub 업로드 등 모든 명령은 에이전트가 실행하며, 사용자는 계정 가입, 브라우저 인증 등 승인만 합니다.) (만약 해당 파일이 없으면, 사용자에게 이 코드를 GitHub 저장소에 직접 푸시하도록 안내합니다.) 그런 다음 사용자에게 Harness로 돌아가 **Code** 화면에서 업로드된 저장소를 로드하고, **Lint** 화면에서 **Lint 검증**을 실행하도록 안내합니다. (검증 중에 **Deliverables** 화면에 저장소가 자동으로 등록되며, 점수(Deliverables 화면에 표시됨)는 구현이 명세와 얼마나 일치하는지 보여줍니다. 낮은 점수는 수정 가이드를 제공합니다.)