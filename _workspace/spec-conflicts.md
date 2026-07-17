# 명세 충돌 분석 (Phase 1 STOP 보고용)

> 이 파일은 00-ORCHESTRATOR.md 의 "durable intermediate artifacts" 규칙에 따라 작성됨.
> 각 Phase 시작 시 재확인할 것.

## 충돌 A — API ↔ Service 배치가 애그리게이트 소유권과 어긋남 (심각)

`1_spack.md` 의 `구현 서비스` 필드와 `3_architecture.md` 의 `API ↔ Service Mapping` 표가
같은 문서 안의 `owned_aggregates` / 서비스 역할 / Connection Map / `2_ddd.md` 의
바운디드 컨텍스트와 광범위하게 어긋남.

### 근거가 되는 권위 소스 (서로 일치함)
- `3_architecture.md` §2 owned_aggregates
- `3_architecture.md` §4 Connection Map (예: "모바일 앱 → 사용자 인증 서비스 : 사용자 인증 및 역할 선택 API 호출")
- `2_ddd.md` 바운디드 컨텍스트 경계
- `00-ORCHESTRATOR.md` Phase 구성 (예: Phase 2 = 사용자 인증 서비스에 소셜 로그인 구현)

### 애그리게이트 소유권 (권위)
| 서비스 | owned_aggregates |
|---|---|
| 결제 정산 서비스 | Payment (+Refund, Settlement) |
| 돌봄 예약 서비스 | CareBooking, PreMeeting, RecurringCareBooking |
| 돌봄 일정 서비스 | CareSchedule |
| 돌봄 진행 서비스 | DailyLog, WalkRecord (+CheckinCheckoutRecord, DailySummary, WalkPathPoint) |
| 분쟁 관리 서비스 | Dispute |
| 사용자 인증 서비스 | User (+AuthToken) |
| 시터 관리 서비스 | Sitter, Review |
| 펫 관리 서비스 | Pet |
| 알림 워커 | Notification |

### 35개 API 대조표
| API | 1_spack | 3_architecture | 소유권 기준 | 판정 |
|---|---|---|---|---|
| POST /pets | 펫 관리 | 돌봄 진행 | 펫 관리 | 문서 간 불일치 |
| PATCH /pets/{petId} | 결제 정산 | 결제 정산 | 펫 관리 | 둘 다 어긋남 |
| POST /careschedules | 돌봄 진행 | 돌봄 진행 | 돌봄 일정 | 둘 다 어긋남 |
| GET /sitters | 시터 관리 | 시터 관리 | 시터 관리 | ✅ 일치 |
| GET /sitters/{id} | 시터 관리 | 시터 관리 | 시터 관리 | ✅ 일치 |
| POST /carebookings | 돌봄 진행 | 돌봄 진행 | 돌봄 예약 | 둘 다 어긋남 |
| PATCH /carebookings/{id}/accept | 돌봄 예약 | 결제 정산 | 돌봄 예약 | 문서 간 불일치 |
| POST /carebookings/{id}/dailylogs | 돌봄 진행 | 돌봄 진행 | 돌봄 진행 | ✅ 일치 |
| POST /carebookings/{id}/reviews | 시터 관리 | 돌봄 진행 | 시터 관리 | 문서 간 불일치 |
| POST /carebookings/{id}/checkin | 돌봄 진행 | 돌봄 진행 | 돌봄 진행 | ✅ 일치 |
| POST /carebookings/{id}/checkout | 돌봄 진행 | 돌봄 진행 | 돌봄 진행 | ✅ 일치 |
| GET /carebookings/{id}/timeline | 돌봄 예약 | 돌봄 예약 | 돌봄 예약 | ✅ 일치 |
| GET /carebookings/{id}/walks | 돌봄 진행 | 돌봄 진행 | 돌봄 진행 | ✅ 일치 |
| POST /carebookings/{id}/walks/end | 돌봄 진행 | 돌봄 예약 | 돌봄 진행 | 문서 간 불일치 |
| POST /carebookings/{id}/walks/start | 사용자 인증 | 사용자 인증 | 돌봄 진행 | 둘 다 어긋남 |
| GET /carebookings/{id}/dailysummary | 돌봄 진행 | 시터 관리 | 돌봄 진행 | 문서 간 불일치 |
| PATCH /carebookings/{id}/dailysummary/sendtime | 결제 정산 | 결제 정산 | 돌봄 진행 | 둘 다 어긋남 |
| POST /sitters/registrations | 돌봄 예약 | 돌봄 예약 | 시터 관리 | 둘 다 어긋남 |
| PATCH /sitters/{id}/status | 시터 관리 | 시터 관리 | 시터 관리 | ✅ 일치 |
| POST /auth/social/google/login | 시터 관리 | 시터 관리 | 사용자 인증 | 둘 다 어긋남 |
| POST /auth/social/kakao/login | 돌봄 예약 | 돌봄 예약 | 사용자 인증 | 둘 다 어긋남 |
| PUT /users/{id}/role | 돌봄 예약 | 돌봄 예약 | 사용자 인증 | 둘 다 어긋남 |
| POST /carebookings/{id}/premeetings | 사용자 인증 | 사용자 인증 | 돌봄 예약 | 둘 다 어긋남 |
| PATCH /premeetings/{id}/status | 돌봄 예약 | 돌봄 예약 | 돌봄 예약 | ✅ 일치 |
| GET /users/{id}/dashboard/owner | 펫 관리 | 펫 관리 | (집계 API — 판단 필요) | 보류 |
| GET /users/{id}/dashboard/sitter | 펫 관리 | 펫 관리 | (집계 API — 판단 필요) | 보류 |
| POST /payments | 펫 관리 | 시터 관리 | 결제 정산 | 문서 간 불일치 + 둘 다 어긋남 |
| POST /payments/{id}/settle | 돌봄 예약 | 돌봄 예약 | 결제 정산 | 둘 다 어긋남 |
| POST /carebookings/{id}/cancel | 시터 관리 | 시터 관리 | 돌봄 예약 | 둘 다 어긋남 |
| GET /sitters/{id}/earnings | 돌봄 일정 | 돌봄 일정 | 결제 정산 | 둘 다 어긋남 |
| POST /carebookings/{id}/disputes | 돌봄 진행 | 돌봄 진행 | 분쟁 관리 | 둘 다 어긋남 |
| PATCH /disputes/{id}/status | 분쟁 관리 | 분쟁 관리 | 분쟁 관리 | ✅ 일치 |
| GET /users/{id}/favorite-sitters | 돌봄 예약 | 돌봄 예약 | 돌봄 예약 | ✅ 일치 |
| POST /recurring-carebookings | 사용자 인증 | 사용자 인증 | 돌봄 예약 | 둘 다 어긋남 |
| PATCH /recurring-carebookings/{id}/sessions/{sid}/skip | 분쟁 관리 | 분쟁 관리 | 돌봄 예약 | 둘 다 어긋남 |

**집계: 11/35 일치, 19/35 소유권과 어긋남, 5/35 는 두 문서끼리도 서로 다름.**

### 배치 사유 컬럼 자체가 자기모순
`3_architecture.md` §5 의 "배치 사유" 가 배치와 앞뒤가 안 맞음:
- `PATCH /api/v1/pets/{petId} — 펫 프로필 수정 | 결제 정산 서비스 | "Payment/Settlement 도메인 비즈니스 로직 담당"`
- `POST /api/v1/careschedules — 돌봄 일정 등록 | 돌봄 진행 서비스 | "돌봄 체크인/체크아웃 비즈니스 로직 담당"`
- `POST /api/v1/auth/social/kakao/login — 소셜 로그인 | 돌봄 예약 서비스 | "시터 대시보드 돌봄 신청/일정 관련 비즈니스 로직 담당"`
→ 생성 과정에서 행이 뒤섞인 버그로 판단됨. 추측으로 메우지 말 것.

## 충돌 B — 알림 워커 포트 미정 ⚠️
`3_architecture.md` SVC-11: `Port: 0 ⚠️ (Frontend 외엔 명세 필요)`
그러나 Connection Map 상 6개 서비스가 알림 워커로 HTTP/REST(api-key) 호출을 보냄 → 포트 필요.
→ Phase 12 전에 확인 필요.

## 충돌 C — 백엔드 9개 서비스 전부 Port 8080
로컬에서 동시 구동 시 충돌. Docker 컨테이너 내부 포트로는 문제 없으나
호스트 포트 매핑은 별도 지정 필요 → Phase 1 Task 1.3 에서 docker-compose 로 해소 예정.

## 스펙 갭 ⚠️ 5건 (IMPLEMENTATION-CHECKLIST.md 명시) — 요청 스펙 미정
1. `PATCH /api/v1/carebookings/{bookingId}/accept`
2. `POST /api/v1/carebookings/{bookingId}/checkin`
3. `POST /api/v1/carebookings/{bookingId}/checkout`
4. `POST /api/v1/carebookings/{bookingId}/walks/start`
5. `POST /api/v1/payments/{paymentId}/settle`
→ 해당 Phase STOP 에서 사용자 확인 후 구현.

## 충돌 D — enum 값이 1_spack 과 2_ddd 사이에서 다름

| 대상 | 1_spack.md (API 계약) | 2_ddd.md (도메인 불변식) | 채택 |
|---|---|---|---|
| CareBooking.status | PENDING, ACCEPTED, REJECTED, COMPLETED, CANCELLED, DISPUTED (6) | REQUESTED, CONFIRMED, CANCELLED, COMPLETED, DISPUTED (5) | **1_spack** |
| Sitter.status | PENDING, APPROVED, REJECTED (3) | PENDING_APPROVAL, APPROVED, REJECTED, INACTIVE (4) | **1_spack** |
| Dispute.status | OPEN, IN_PROGRESS, RESOLVED (3) | PENDING, RESOLVED, REJECTED (3) | **1_spack** |
| Payment.status | PENDING, COMPLETED, FAILED, REFUNDED (4) | PENDING, COMPLETED, CANCELLED, REFUNDED (4) | **1_spack** |
| RecurringCareBooking.status | ACTIVE, PAUSED, CANCELLED (3) | ACTIVE, CANCELLED (2) | **1_spack** |
| User.role | pet_owner, pet_sitter, admin (소문자) | PET_OWNER, SITTER, ADMIN (대문자) | **1_spack** |

**채택 근거**: enum 값은 FE↔BE 가 주고받는 실제 전송 값(wire value)이므로 API 계약 문서인
`1_spack.md` 을 따라야 FE/BE 가 서로 맞물린다. `2_ddd.md` 불변식은 상태 개수·전이 의미를
검증하는 용도로만 사용. → Phase 1 STOP 에서 사용자 확인 대상.

## 충돌 E — 같은 엔티티 속성 개수가 두 문서에서 다름 (합집합으로 해소)
IMPLEMENTATION-CHECKLIST 가 `Entities(20)` 와 `Domain Entities(9)` 를 **각각 별도 항목**으로
세고 있어, 두 정의를 모두 만족해야 함 → **합집합** 채택.

| 엔티티 | 1_spack | 2_ddd | 합집합 처리 |
|---|---|---|---|
| DailySummary | 11속성 (summaryDate, ownerId, sitterId, scheduledSendTime …) | 9속성 (dailyLogId, summaryText …) | 양쪽 모두 포함 |
| CheckinCheckoutRecord | 5속성 | 6속성 (dailyLogId 추가) | dailyLogId 포함 |
| Refund | 7속성 (bookingId, reason) | 6속성 (refundPolicy) | 양쪽 모두 포함 |
| Settlement | 6속성 (settlementDate) | 6속성 (paidAt) | 양쪽 모두 포함 |
| RecurringCareBookingSession | 6속성 (skipReason) | 5속성 (sitterUnavailable) | 양쪽 모두 포함 |

## Review 애그리게이트 위치 (경미)
- `3_architecture.md`: 시터 관리 서비스가 Review 를 owned_aggregate 로 소유
- `2_ddd.md`: Review 는 CareBooking 애그리게이트 소속 Domain Entity (DENT-04)
→ CLAUDE.md 규칙상 충돌 시 `3_architecture.md` 가 최종 권위 → 시터 관리 서비스에 배치.
