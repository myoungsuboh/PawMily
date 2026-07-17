# 의사결정 기록 (사용자 확인 완료)

> 00-ORCHESTRATOR 의 "durable intermediate artifacts" 규칙에 따라 유지.
> 각 Phase 시작 시 재확인할 것. 모든 항목은 **사용자에게 확인받은 결정**입니다.

---

## DEC-01 — 개발 도구 설치 방식
**결정 (사용자 확인)**: 필요한 도구를 설치한다.

**실제 구성**:
| 항목 | 결과 | 비고 |
|---|---|---|
| JDK 21 | `C:\Users\82102\.jdks\jdk-21.0.11+10` (Temurin 21.0.11 LTS) | winget 이 UAC 승인 대기로 10분 이상 멈춰 있어, **관리자 권한이 필요 없는 zip 방식**으로 전환. `JAVA_HOME` + `PATH` 사용자 범위 설정 |
| Docker | **Docker Desktop 설치 안 함** | WSL2 Ubuntu 22.04 안에 Docker 26.1.4 + Compose v2.27.1 이 **이미 존재**하고 데몬도 구동 중이어서 그대로 사용. 결과(=docker compose 로 PostgreSQL·Redis 구동)는 동일하며 UAC 불필요 |
| Gradle | 8.14.5 (wrapper 커밋됨) | Spring Boot 3.5.3 이 Gradle 9 보다 먼저 릴리스되어 플러그인 호환이 불확실 → 검증된 8.x 최신으로 고정 |
| Node | 18.20.4 (기존 설치 유지) | ⚠️ 아래 DEC-04 참조 |

**DB 접근 경로**: Spring Boot 는 Windows 에서 실행, PostgreSQL·Redis 는 WSL 내 Docker.
WSL2 localhost 포워딩으로 `127.0.0.1:5432` / `127.0.0.1:6379` 도달 확인 완료.

---

## DEC-02 — API 를 어느 서비스에 배치할 것인가
**결정 (사용자 확인)**: **애그리게이트 소유권 기준의 상식적인 배치로 정리**한다.

**배경**: `1_spack.md` 의 `구현 서비스` 와 `3_architecture.md` §5 의 API↔Service 표가
같은 문서 안의 `owned_aggregates`·Connection Map·`2_ddd.md` 컨텍스트 경계와 광범위하게 어긋남.
35개 중 **11개만 일치, 19개는 소유권과 불일치, 5개는 두 문서끼리도 서로 다름**.
(예: `POST /api/v1/payments` → 1_spack 은 "펫 관리 서비스", 3_architecture 는 "시터 관리 서비스"
— 정작 Payment 를 소유한 결제 정산 서비스는 어느 쪽에도 없음)
"배치 사유" 컬럼 자체가 행과 앞뒤가 맞지 않아 **생성 과정의 행 셔플 버그**로 판단.

**적용 기준** (서로 일치하는 4개 소스를 권위로 채택):
`3_architecture.md` §2 owned_aggregates · §4 Connection Map · `2_ddd.md` 컨텍스트 · `00-ORCHESTRATOR` Phase 구성

**확정 배치표** — 상세는 [spec-conflicts.md](spec-conflicts.md) 참조:
| 서비스 | 담당 API |
|---|---|
| user-auth-service | `POST /auth/social/google/login`, `POST /auth/social/kakao/login`, `PUT /users/{userId}/role` |
| pet-service | `POST /pets`, `PATCH /pets/{petId}` |
| sitter-service | `GET /sitters`, `GET /sitters/{sitterId}`, `POST /sitters/registrations`, `PATCH /sitters/{sitterId}/status`, `POST /carebookings/{id}/reviews` |
| care-booking-service | `POST /carebookings`, `PATCH /carebookings/{id}/accept`, `GET /carebookings/{id}/timeline`, `POST /carebookings/{id}/cancel`, `POST /carebookings/{id}/premeetings`, `PATCH /premeetings/{id}/status`, `POST /recurring-carebookings`, `PATCH /recurring-carebookings/{id}/sessions/{sid}/skip`, `GET /users/{id}/favorite-sitters` |
| care-schedule-service | `POST /careschedules` |
| care-progress-service | `POST /carebookings/{id}/dailylogs`, `POST /carebookings/{id}/checkin`, `POST /carebookings/{id}/checkout`, `POST /carebookings/{id}/walks/start`, `POST /carebookings/{id}/walks/end`, `GET /carebookings/{id}/walks`, `GET /carebookings/{id}/dailysummary`, `PATCH /carebookings/{id}/dailysummary/sendtime` |
| payment-service | `POST /payments`, `POST /payments/{id}/settle`, `GET /sitters/{id}/earnings` |
| dispute-service | `POST /carebookings/{id}/disputes`, `PATCH /disputes/{id}/status` |
| pet-service | `GET /users/{id}/dashboard/owner`, `GET /users/{id}/dashboard/sitter` — 집계 API. 두 문서 모두 펫 관리 서비스로 일치하므로 **문서 그대로 유지** |

> ⚠️ 감사 시 주의: `IMPLEMENTATION-CHECKLIST.md` 의 `[→ 서비스]` 표기는 위 셔플 버그를 그대로
> 물려받았으므로, 체크 시 **실제 배치(위 표)** 기준으로 경로를 적는다.

---

## DEC-03 — 네이티브 모바일 앱 (SVC-01) 범위
**결정 (사용자 확인)**: **모바일 웹(SVC-02)만 구현한다. 네이티브 앱은 만들지 않는다.**

**근거**:
1. **iOS 는 이 PC 에서 물리적으로 불가능** — Xcode 는 macOS 전용. 도구 설치로 해결되는 문제가 아님.
2. `3_architecture.md` §2 기준 SVC-01 과 SVC-02 의 `CONNECTS_TO` 목록이 **완전히 동일** (8개 백엔드 전부).
   즉 모바일 웹만으로 16개 화면 + 전체 API 연동이 성립하며, 사용자의 완성 기준
   (FE↔BE↔DB 가 실제로 연결되어 동작)을 충족함.
3. 앱을 병행하면 Phase 2~12 의 모든 FE 작업이 2배가 되는데, 결과물은 여전히 반쪽(안드로이드만).

**영향 — 이후 Phase 에서 이렇게 처리한다**:
- Phase 2~12 의 "모바일 앱/웹 프론트엔드(FE)" 태스크 → **`FE/web` (Vue) 로만 구현**
- Phase 9 Task 9.3 (체크인/체크아웃·산책 기록) → Android ForegroundService 대신
  **브라우저 Geolocation `watchPosition`** 으로 구현. POL-13("산책 시작·종료 버튼을 눌렀을 때만 활성화")과
  story_04_5 의 요구사항은 충족되나, **화면이 꺼진 상태의 백그라운드 추적은 불가** (웹 플랫폼 한계).
- 아래 mobile 계열 skills 는 이번 구현 범위에서 적용 대상 없음:
  `mobile/build.gradle-project-structure.md`, `mobile/ForegroundService-*`, `mobile/ActivityCompat-*`,
  `mobile/FCM-push-notifications.md`, `mobile/SwiftUI-*`, `mobile/kotlin-android-kotlin.md`,
  `mobile/NavController-*`, `mobile/ViewModel-*`, `mobile/Keychain-*`, `mobile/ktor-*` 등
  → Phase 12 푸시 알림은 **웹 알림(WebSocket)** 으로 구현 (`frontEnd/WebSocket-realtime-client.md`)
- `IMPLEMENTATION-CHECKLIST.md` 의 `Service 모바일 앱 프론트엔드 (Native (iOS/Android))` 1개 항목은
  **플랫폼 제약으로 미구현** — 사유를 명시하고 체크하지 않음 (거짓 체크 금지)

---

## DEC-05 — 토큰 갱신 엔드포인트 추가 (스펙 외)
**결정**: `POST /api/v1/auth/token/refresh` 를 추가한다.

**근거** — `1_spack.md` 의 35개 API 목록에는 없으나, 아래 4곳이 갱신 경로를 요구한다:
1. `00-ORCHESTRATOR` Task 2.1 — "JWT 토큰 발급 및 **갱신** 로직"
2. `skills/security/spring-security-security-backend.md` 규칙 3 — "리프레시 토큰은 회전 방식으로 재발급"
3. `skills/security/jwt-jwt-refresh-rotation.md` 전체 — 회전 자체가 갱신 경로를 전제
4. `skills/frontEnd/http-client-api-standard.md` 규칙 3 — "401 시 토큰 갱신을 1회 시도하고 원래 요청 재시도"

이 엔드포인트가 없으면 로그인 응답의 `refreshToken` 이 쓸 데가 없어진다.
→ Phase 2 STOP 에서 사용자에게 보고.

## DEC-06 — 소셜 로그인 개발용 스텁 (사용자 확인 완료)
**결정 (사용자 확인)**: 실제 Google/Kakao 키 발급 전까지 **개발용 로그인 경로**로 진행한다.

**구현**:
| 항목 | 내용 |
|---|---|
| 실제 연동 코드 | **그대로 구현되어 있음** — `GoogleTokenVerifier`(ID token 서명·audience·만료 검증), `KakaoTokenVerifier`(kapi.kakao.com 사용자 정보 API 호출) |
| 스텁 | `StubSocialVerifier` — `local-stub-social` 프로필에서만 등록 |
| 전환 방법 | `.env` 에 `GOOGLE_CLIENT_ID` 등 실제 키를 넣고 `local-stub-social` 프로필을 끄면 **코드 수정 없이** 실제 검증기로 자동 교체 (실제 검증기는 `@Profile("!local-stub-social")`) |
| 운영 유입 차단 | `StubSocialConfig.guardAgainstProduction()` — 활성 프로필에 prod/staging 이 섞이면 **기동 실패** |
| 스텁 토큰 형식 | `stub:<socialId>:<email>` — 형식이 틀리면 실제 제공자와 동일하게 400 INVALID_TOKEN (에러 경로도 검증됨) |

**주 경로는 진짜다**: 로그인 화면 → 실제 REST 호출 → 실제 JWT 발급/회전 → 실제 PostgreSQL 저장.
대체되는 것은 제3자 OAuth 제공자뿐이므로 orchestrator 의
"every screen ships wired to the real BE API" 규칙에 위배되지 않는다.

## DEC-07 — 신규 가입 시 role 초기값 (사용자 확인 완료)
**결정 (사용자 확인)**: 현재 방식 유지 — 신규 가입 시 `pet_owner` 로 시작하고,
로그인/가입 화면(SCREEN-02)의 역할 선택 단계에서 `PUT /users/{userId}/role` 로 확정한다.

**배경**: story_06_2 는 "회원가입 시 보호자 또는 시터 역할을 **선택**"이라 하지만,
`1_spack.md` ENT-18 의 `role` 은 필수(O)이고 enum 에 '미선택' 값이 없다.
소셜 로그인 응답에도 role 이 없어 가입 직후 시점의 값이 스펙에 정의되지 않았다 (충돌 H).

**근거**: 스펙에 없는 enum 값을 새로 만들지 않으므로 `1_spack.md` 계약을 그대로 지킨다
(CLAUDE.md 규칙 3: 요구사항을 지어내지 말 것). 역할 선택 화면이 로그인 직후 바로 이어지므로
정상 흐름에서는 사용자가 반드시 선택하게 된다.

**남는 한계**: 역할 선택 화면에서 이탈하면 선택하지 않은 사용자가 `pet_owner` 로 남는다.
`roleConfirmed` 플래그(FE 스토어)로 선택 완료 여부를 구분하고 있으나 서버에는 저장되지 않는다.
→ 향후 필요 시 재검토.

## DEC-08 — FE 는 서비스별 base URL 을 쓴다
**결정**: 단일 `VITE_API_BASE_URL` 대신 서비스별 base URL (`src/api/endpoints.ts`).

**근거**: `3_architecture.md` §4 Connection Map 상 모바일 웹은 **8개 백엔드 서비스에 각각**
직접 연결한다 — 설계에 API 게이트웨이가 없다. 단일 base URL 은 설계와 어긋난다.
(Phase 2 브라우저 검증에서 FE 가 8080 을 호출해 실패하며 드러남)

**주의**: HTTP 클라이언트 **인스턴스는 여전히 하나**다
(`skills/frontEnd/http-client-api-standard.md` 규칙 1 — 인스턴스를 여러 개 만들면
인터셉터(토큰 첨부·401 갱신·언랩)가 누락된다). client 는 baseURL 없이 두고
각 API 모듈이 `SERVICE.*` 로 전체 URL 을 만들어 넘긴다.

## DEC-09 — 조회 엔드포인트 보강 (스펙 외, 화면이 요구)
**결정**: 화면 설명이 명백히 요구하지만 35개 API 목록에 없는 **조회** 엔드포인트를 추가한다.

| 추가 | 근거 화면 | 없으면 생기는 문제 |
|---|---|---|
| `GET /api/v1/pets?ownerId=` | SCREEN-03 마이 펫 — "등록된 펫 목록을 **표시**하고" | 등록/수정 API 만으로는 목록을 그릴 수 없음 |

**원칙**: 기능을 지어내지 않는다 (CLAUDE.md 규칙 3). 추가하는 것은 **이미 스펙에 있는 화면이
동작하는 데 반드시 필요한 읽기 경로**뿐이며, 새로운 비즈니스 규칙·엔티티·상태를 만들지 않는다.
쓰기 API 는 스펙에 있는 것만 구현한다.
→ Phase 3 STOP 에서 사용자에게 보고.

## DEC-04 — Node 18 (EOL) 유지 ⚠️ 사용자 확인 필요
**현재 상태**: Node 18.20.4 사용 중. **2025년 4월에 EOL(지원 종료)** 된 버전이라 보안 패치가 나오지 않음.

**영향**: 최신 Vite 8 은 Node ≥20.19 를 요구하므로, Node 18 을 지원하는 **Vite 6.4.3 으로 고정**함.
빌드·린트·타입체크 모두 정상 동작 확인 완료 (`npm run build`, `npm run lint` 그린).
설치 시 transitive 의존성 `eslint-visitor-keys@5` 가 EBADENGINE 경고를 내지만 실제 동작에는 문제 없음.

**권장**: 사용자의 Node 를 임의로 교체하지 않았음. Node 22 LTS 로 올리면 최신 툴체인 사용 가능.
→ **Phase 1 STOP 보고에서 사용자에게 확인 요청**.
