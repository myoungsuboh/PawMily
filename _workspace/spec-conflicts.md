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

## 충돌 A-2 — Screen ↔ API 매핑도 같은 방식으로 뒤섞임 (충돌 A 와 동일 버그)
**발견 Phase**: 2

`1_spack.md` §5 Screens 의 "호출 API" 목록이 각 화면의 **설명·Story·다음 화면**과 어긋남.
API ID → endpoint 매핑 자체는 §1 의 문서 순서와 정확히 일치하여 **정상**이므로,
뒤섞인 것은 **Screen → API ID 배정**이다. 화면별 API 개수는 보존된 채 ID 만 섞였다.

### 근거 (설명과 호출 API 가 정면으로 안 맞는 예)
| 화면 | 설명 (권위) | 문서상 호출 API | 명백한 모순 |
|---|---|---|---|
| SCREEN-01 결제 | "결제 수단을 선택하고 결제를 진행" | API-19 `PATCH /sitters/{id}/status` | 결제 화면이 시터 심사를 승인? |
| SCREEN-02 로그인/가입 | "소셜 로그인 버튼과 역할 선택 옵션" | API-26/25/34 (대시보드 조회, 정기돌봄 신청) | 로그인 화면에 로그인 API 가 없음 |
| SCREEN-09 시터 마이페이지 | "시터의 수입 및 정산 내역을 표시" | API-03 `POST /careschedules` | 수입 조회 화면이 돌봄일정을 등록? |
| SCREEN-15 돌봄 일정 | "일정 목록을 표시하고 일정을 추가" | API-11 `POST .../checkout` | 일정 화면이 체크아웃? |
| SCREEN-16 정기 돌봄 설정 | "반복 요일, 기간, 시간 설정" | API-21 카카오 로그인, API-32 분쟁 상태 변경 | 정기돌봄 설정에 정기돌봄 API 가 없음 |

### 적용 기준 (DEC-02 와 동일 — 사용자 승인된 "상식적인 배치" 원칙)
화면의 **설명 + 구현 Story + 다음 화면**을 권위로 삼아 재배정한다.

| 화면 | 경로 | 올바른 호출 API |
|---|---|---|
| SCREEN-01 결제 | `/payment` | API-27 `POST /payments` |
| SCREEN-02 로그인/가입 | `/auth/login` | API-20 google login, API-21 kakao login, API-22 `PUT /users/{id}/role` |
| SCREEN-03 마이 펫 | `/my-pets` | API-01 `POST /pets`, API-02 `PATCH /pets/{id}` |
| SCREEN-04 보호자 메인 | `/owner/dashboard` | API-25 `GET /users/{id}/dashboard/owner` |
| SCREEN-05 사전 미팅 예약 | `/carebookings/{id}/premeeting` | API-23 `POST .../premeetings`, API-24 `PATCH /premeetings/{id}/status` |
| SCREEN-06 서비스 인트로 | `/intro` | (없음 — 정적 화면. 문서도 API 없음으로 일치) |
| SCREEN-07 시터 검색 | `/sitter/search` | API-04 `GET /sitters` ✅ 문서와 일치 |
| SCREEN-08 시터 등록 및 심사 | `/sitter/registration` | API-18 `POST /sitters/registrations`, API-19 `PATCH /sitters/{id}/status` |
| SCREEN-09 시터 마이페이지 | `/sitter/mypage` | API-30 `GET /sitters/{id}/earnings` |
| SCREEN-10 시터 메인 | `/sitter/dashboard` | API-26 `GET /users/{id}/dashboard/sitter` |
| SCREEN-11 시터 프로필 상세 | `/sitter/{id}/profile` | API-05 `GET /sitters/{id}` ✅ (문서의 API-12 timeline 은 오배정) |
| SCREEN-12 단골 시터 목록 | `/favorite-sitters` | API-33 `GET /users/{id}/favorite-sitters` |
| SCREEN-13 돌봄 신청 | `/carebookings/apply` | API-06 `POST /carebookings` |
| SCREEN-14 돌봄 상세 | `/carebookings/{id}/detail` | API-12 timeline, API-07 accept, API-08 dailylogs, API-09 reviews, API-10 checkin, API-11 checkout, API-13 walks, API-14 walks/end, API-15 walks/start, API-16 dailysummary, API-17 sendtime, API-31 disputes |
| SCREEN-15 돌봄 일정 | `/care-schedules` | API-03 `POST /careschedules` |
| SCREEN-16 정기 돌봄 설정 | `/recurring-carebookings/settings` | API-34 `POST /recurring-carebookings`, API-35 `PATCH .../sessions/{sid}/skip` |

> 감사 시 주의: `IMPLEMENTATION-CHECKLIST.md` 의 Screen 항목에 적힌 API ID 목록도
> 이 셔플을 그대로 물려받았다. 체크는 **위 표 기준**으로 한다.

## 충돌 H — 신규 가입 시 role 초기값 미정 ⚠️
**발견 Phase**: 2

story_06_2 는 "신규 사용자는 회원가입 시 보호자 또는 시터 역할을 **선택**"이라고 한다.
그러나 `1_spack.md` ENT-18 의 `role` 은 **필수(O)** 이고 enum 에 '미선택' 값이 없다.
소셜 로그인 응답(`{userId, accessToken, refreshToken}`)에도 role 이 없어, 가입 직후 시점에
role 을 무엇으로 둘지 스펙에 정의가 없다.

**현재 처리**: 신규 가입 시 `pet_owner` 로 시작하고, 로그인/가입 화면(SCREEN-02)의
역할 선택 단계에서 `PUT /users/{userId}/role` 로 확정한다.
→ **Phase 2 STOP 에서 사용자 확인 대상.**

## 충돌 I — `unreadMessages` 의 데이터 출처가 설계에 없음 ⚠️
**발견 Phase**: 3

`GET /api/v1/users/{userId}/dashboard/sitter` 응답이 요구:
```
| unreadMessages | array | O | item: MessageSummary | 미확인 메시지 목록 (최신순) |
예시: {"messageId": "uuid-789", "sender": "이보호자", "content": "안녕하세요"}
```
그러나 **`MessageSummary` 스키마도, Message 엔티티도, 메시징 API 도 설계 어디에도 없다.**
(1_spack.md §2 Entities 20개 · IMPLEMENTATION-CHECKLIST Entities 20개 어디에도 Message 없음.
 35개 API 에도 메시지 송수신 API 없음. 화면 목록에도 채팅/메시지 화면 없음.)

**가장 가까운 것**: `Notification` (ENT-08) — `userId`, `message`, `isRead`, `createdAt` 보유.
`is_read=false` 인 알림이 곧 "미확인 메시지"에 대응한다고 보는 것이 자연스럽다.
다만 `sender` 에 해당하는 필드가 Notification 에 없다.

**현재 처리**: `notifications` 테이블에서 `is_read = false` 인 행을 최신순으로 조회해 매핑
(`notificationId`→`messageId`, `message`→`content`). `sender` 는 파생 가능한 출처가 없어 제외.
Phase 3 시점에는 알림이 아직 생성되지 않으므로 실제로 빈 배열이 반환된다 —
이는 목(mock)이 아니라 **정직한 빈 결과**이며, Phase 12(알림 시스템)에서 데이터가 채워지면
같은 쿼리가 그대로 값을 돌려준다.
→ **Phase 3 STOP 에서 사용자 확인 대상.**

## 충돌 J — 대시보드 API 가 소유하지 않은 애그리게이트를 읽어야 함
**발견 Phase**: 3

`GET /users/{id}/dashboard/owner` 는 `ongoingCare`(CareBooking) 와 `recommendedSitters`(Sitter) 를,
`dashboard/sitter` 는 `newBookings`(CareBooking) 와 `upcomingSchedules`(CareSchedule) 를 요구한다.
그런데 두 API 의 담당 서비스는 **펫 관리 서비스**(Pet 만 소유)이고,
`3_architecture.md` §4 Connection Map 상 펫 관리 서비스의 outgoing 은
**주 데이터베이스 · 캐시 저장소뿐** — 다른 서비스로의 호출 경로가 없다.

**채택**: 두 문서(1_spack·3_architecture)가 이 API 에 대해서는 **서로 일치**하므로 문서를 그대로 따른다
(DEC-02 의 예외 — 셔플 흔적이 없는 항목). 서비스 간 호출 경로가 설계에 없으므로,
9개 서비스가 공유하는 DB-01 의 테이블을 직접 조회해 구성한다.
이는 애그리게이트 경계를 넘는 읽기지만, **설계가 제공하는 유일한 경로**다.
쓰기는 하지 않고 읽기 전용이며, 각 애그리게이트의 소유 서비스는 그대로 유지된다.

## 충돌 K~M — 시터 검색(GET /sitters) 파라미터가 저장 데이터와 안 맞음
**발견 Phase**: 4

`GET /api/v1/sitters` 의 검색 파라미터 일부가 Sitter 엔티티/저장 스키마로 표현 불가:

### 충돌 K — petType enum(DOG|CAT|ETC) vs availablePetTypes(자유 문자열)
검색 `petType` 은 enum `DOG|CAT|ETC` 인데, `sitter_available_pet_types.pet_type` 은
`item: string` 자유 문자열이고 스펙 예시는 한글("강아지","고양이")이다.
→ **매핑 채택**: DOG↔{dog,강아지,개}, CAT↔{cat,고양이}, ETC↔{etc,기타} (대소문자 무시).
   시터가 해당 집합 중 하나라도 보유하면 매치. `SitterSearchMapping` 에 정의.

### 충돌 L — sortBy DISTANCE 는 좌표가 없어 계산 불가
`sortBy=DISTANCE`("가까운 순")를 요구하나 Sitter 는 `location`(자유 문자열)만 있고 좌표가 없다.
지오코딩은 설계 범위 밖(PostGIS 는 Phase 9 산책 경로용). → **REVIEW_COUNT 는 정상 구현**,
`DISTANCE` 는 좌표가 없어 결정적 대체 정렬(location 일치 후 created_at)로 처리하고 로그로 알림.
기능 자체를 지어내지 않음(가짜 거리 계산 금지).

### 충돌 M — 응답에 페이지네이션 메타데이터 없음 (스펙 vs pagination-filtering 스킬)
스펙 응답은 `{sitters: [...]}` 배열뿐 — `pagination-filtering` 스킬 규칙 2(next_cursor/total/has_more)와 충돌.
→ **스펙의 응답 형태 유지**(FE 계약 보존). 대신 규칙 4(기본 정렬 명시)·규칙 5(최대 개수 상한)는
   적용해 무한 결과를 막고, 상한 초과 시 로그로 알림(silent cap 금지). 규칙 3(화이트리스트)은
   sortBy/careType/petType 을 enum 으로, filter/region 은 파라미터 바인딩으로 인젝션 차단.

### careType/filter 해석
- `careType`(BOARDING|VISITING): 시터가 제공하는 돌봄 유형을 나타내는 구조화 필드가 없음.
  `care_type_badge` 에 키워드(VISITING→방문, BOARDING→위탁/보딩) 포함(ILIKE)으로 근사 매치.
- `filter`(자유 문자열 배열, 예 '고양이 가능'): `care_type_badge` 완전일치(ANY, 파라미터 바인딩)로
  모두 보유(AND) 검사. 값은 바인딩되어 인젝션 불가.
→ 모두 **Phase 4 STOP 에서 사용자 확인 대상**.

### date 필터 해석
검색 `date`(필수)는 `sitter_available_dates` 에 해당 날짜가 있는 시터만 매치(EXISTS).
가용 날짜를 등록하지 않은 시터는 노출되지 않음 — 스펙이 date 를 필수 조건으로 명시하므로 정직한 해석.

## Phase 4 적대적 리뷰 결과 (다중 에이전트 워크플로우, 18 발견 → 5 확정)
23개 에이전트(5 렌즈 리뷰 + 각 발견 적대적 검증)가 시터 검색/프로필 코드를 감사.
확정 5건 전부 수정함. 기각 13건은 오탐(예: "프로필이 미승인 시터 노출" 4회 제기 → 스펙이
프로필을 익명·status 게이트 없음으로 명시하므로 게이트 추가는 요구사항 발명(CLAUDE.md 규칙 3) → 기각).

수정한 확정 findings:
1. **Turkish-i 로케일 버그** — `toUpperCase()` 가 기본 로케일 사용 → 터키/아제리 로케일에서
   "visiting"→"VİSİTİNG" 로 enum 매칭 실패, 유효 값이 400 거부됨. → `toUpperCase(Locale.ROOT)`.
2. **DISTANCE 대체 정렬 미로깅** — 충돌 L 이 "로그로 알림"을 요구했으나 미구현. → search() 에 로그 추가.
3. **careType=BOARDING 이 '위탁'만 매치** — 충돌 M 은 "위탁/보딩" 2키워드를 요구했으나 '위탁' 단일만 구현.
   → CareTypeFilter 를 키워드 리스트(BOARDING=[위탁,보딩], VISITING=[방문])로, 매퍼 OR 매치.
4. **region LIKE 와일드카드 미이스케이프** — region='%' 또는 '_' 가 리터럴 아닌 와일드카드로 해석.
   인젝션은 아님(바인딩)이나 결과 왜곡. → 서비스에서 LIKE 특수문자 이스케이프 + 매퍼 ESCAPE 절.

## 충돌 N~P — 시터 등록/심사 (Phase 5) ⚠️
**발견 Phase**: 5

### 충돌 N — 등록 신청의 필요 역할 [pet_owner] 이 기능과 모순
`POST /sitters/registrations` 의 필요 역할은 `[pet_owner]` 이나, 이 API 는 "펫시터 지망생"이
시터가 되려고 신청하는 것이다. 또 같은 절의 설명은 "**로그인한 사용자만** 시터 등록을 신청할 수
있습니다"로 역할을 넓게 적는다. 신규 가입 시 "시터로 시작"을 고른 사용자는 role=pet_sitter 가 되어
[pet_owner] 게이트에 걸려 등록이 불가해지는 모순이 생긴다.
→ **채택**: 설명("로그인한 사용자만")을 따라 **인증된 사용자 누구나** 자기 자신(userId==requester)에
   대해 등록 가능. 중복은 409 로 차단. role 하드게이트는 적용하지 않음. → Phase 5 STOP 확인 대상.

### 충돌 O — 승인이 사용자 role 을 바꾸지 않음 (서비스 경계)
시터 승인(PATCH status=APPROVED) 후 사용자의 role 이 pet_sitter 로 바뀌어야 시터 대시보드를 볼 수
있으나, role 은 user-auth 서비스(users 테이블) 소유이고 `3_architecture.md` §4 상 sitter-service 의
outgoing 에 user-auth 호출 경로가 없다(DB·알림워커·cache 뿐). 스펙도 승인이 role 을 바꾼다고
명시하지 않는다.
→ **채택**: 승인은 sitter.status 만 변경. role 변경은 기존 `PUT /users/{id}/role` 로 사용자가 별도 수행.
   (설계의 서비스 경계를 지킴 — 크로스서비스 호출을 지어내지 않음) → Phase 5 STOP 확인 대상.

### 충돌 P — 등록 화면 프로필 사진: file-upload 스킬 vs 저장 경로 부재
Task 5.2 배정 스킬은 `frontEnd/file.size-file-upload.md`(파일 업로드 검증)이나,
`POST /sitters/registrations` 요청 본문에 이미지 필드가 없고, 35개 API·설계 어디에도 파일 저장
엔드포인트(S3 등)가 없다.
→ **채택**: 등록 폼에 선택적 프로필 사진 피커를 두고 **스킬대로 클라이언트 검증**(용량·확장자·즉시
   피드백·미리보기)을 적용하되, 저장 엔드포인트가 설계에 없으므로 **미리보기 전용**으로 두고 서버에
   전송하지 않는다(스펙 요청 본문 준수). 실제 영속화는 file-storage 엔드포인트 도입 시. → STOP 보고.

### 상태 전이 규칙 (스펙이 부분 정의)
`PATCH status` 의 400 INVALID_STATUS_TRANSITION 은 "현재 상태에서 요청 상태로 변경 불가"만 정의하고
전체 상태기계는 미정. → **채택**: 심사 의미상 **PENDING → APPROVED|REJECTED 만 허용**.
이미 결정된(APPROVED/REJECTED) 시터의 재전이는 INVALID_STATUS_TRANSITION(400). → STOP 확인 대상.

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

## 충돌 F — AuthToken 원문 저장 (스펙) vs 해시 저장 (skills) ★보안
**발견 Phase**: 2

| 소스 | 요구 |
|---|---|
| `1_spack.md` ENT-01 / `2_ddd.md` DENT-09 | AuthToken 속성에 `accessToken`, `refreshToken` 나열 → 원문 저장으로 읽힘 |
| `skills/security/jwt-jwt-refresh-rotation.md` 규칙 4 | "리프레시 토큰 원문이 아니라 해시(SHA-256)만 서버에 저장한다: DB가 유출돼도 토큰을 그대로 쓸 수 없다" |
| 〃 규칙 5 | "액세스 토큰은 메모리에… localStorage는 금지한다" → 서버가 액세스 토큰을 보관할 이유 없음 |
| `POL-20` | 모든 사용자 개인 정보는 암호화되어 저장되어야 한다 |

**채택: skills 우선** — CLAUDE.md 규칙 4("skills/ 규칙을 따르고 절대 위반하지 마세요").
- `access_token` 컬럼 **제거** — stateless JWT 는 서버 보관이 불필요하고, 보관 자체가 유출 표면이 됨
- `refresh_token` 원문 **제거** → `refresh_token_hash` (SHA-256 hex 64자)
- 회전/재사용 탐지/패밀리 무효화를 위해 `family_id`, `used_at`, `revoked_at`, `absolute_expires_at` 추가
→ `V2__auth_token_rotation.sql`

**체크리스트 영향**: `Entity AuthToken (속성 5개)` / `Domain Entity AuthToken (속성 5개)` 항목은
엔티티 자체는 구현되나 속성 구성이 스펙과 다름(보안 규칙 우선). 감사 시 이 사유를 명시한다.

## 충돌 G — 응답 포맷: 공통 래퍼(ApiResponse) vs 스펙의 원시 응답
| 소스 | 요구 |
|---|---|
| `1_spack.md` 각 API 응답 본문 | 예: `{"userId": "...", "accessToken": "...", "refreshToken": "..."}` (래퍼 없음) |
| `skills/backEnd/RestController-spring-boot-rest.md` 규칙 5 | "응답은 공통 포맷 ApiResponse로 감싸 반환한다" |
| `skills/frontEnd/http-client-api-standard.md` 규칙 4 | "서버 공통 래퍼(예: `{ data, ... }`)를 응답 인터셉터에서 풀어 실제 데이터만 호출부에 넘긴다" |

**채택: 공통 래퍼 + FE 인터셉터 언랩** — BE·FE 두 skills 가 서로를 전제하며 일치함.
전송 포맷은 `{success, data, error}`, FE 인터셉터가 `data` 를 벗겨내므로
**호출부가 보는 모양은 `1_spack.md` 의 응답 본문과 정확히 일치**한다 → 두 요구를 모두 만족.

## Review 애그리게이트 위치 (경미)
- `3_architecture.md`: 시터 관리 서비스가 Review 를 owned_aggregate 로 소유
- `2_ddd.md`: Review 는 CareBooking 애그리게이트 소속 Domain Entity (DENT-04)
→ CLAUDE.md 규칙상 충돌 시 `3_architecture.md` 가 최종 권위 → 시터 관리 서비스에 배치.

## 충돌 Q~R — 돌봄 일정/예약 (Phase 6) ⚠️

### 충돌 Q — accept 소유권 `sitterId == userId` 이 데이터 모델상 성립 불가
| 소스 | 요구 |
|---|---|
| `1_spack.md` PATCH accept / GET timeline | 소유권 검사 `CareBooking.sitterId == requester.userId` |
| `V1__init_schema.sql` | `care_bookings.sitter_id` FK → **`sitters.id`** (users.id 아님) |
| 〃 | `sitters.user_id` FK → `users.id` (시터↔사용자 매핑은 여기) |

`sitter_id` 는 시터 애그리거트 id 이고 `requester.userId` 는 사용자 id 라서, 스펙 문구를
문자 그대로 비교하면 **항상 불일치**한다(row-shuffle 유형 불일치, 충돌 K/L/M 과 동일 계열).

**채택: 데이터 모델 기준으로 매핑 후 비교** — FK 제약(Phase 1, er-modeling 도출)이 최종 권위.
- 요청자 `userId` → `sitters.user_id = userId` 로 시터 행을 찾아 `sitters.id` 를 얻고,
  그 값을 `care_bookings.sitter_id` 와 비교한다 (`CareBookingDao.findSitterIdByUserId`).
- 보호자 검사(`ownerId == userId`)는 `owner_id` FK 가 `users.id` 이므로 그대로 비교.
- 사용자에게 승인받은 "상식적인 배치" 원칙의 연장.

### 충돌 R — SITTER_UNAVAILABLE(409) 판정 기준 미명시
`1_spack.md` 는 "선택한 날짜/시간에 시터가 돌봄 불가능"이라고만 기술. 가용성의 구체 기준 부재.

**채택: 데이터 모델이 제공하는 두 신호로 판정** (요구 발명 아님 — 스키마가 근거):
1. 요청 구간 `[startDate, endDate]` 의 **모든 날짜**가 `sitter_available_dates` 에 존재(POL-17 가용일).
2. 구간이 겹치는 **ACCEPTED** 예약이 없어야 함(이중 예약 방지).
→ `CareBookingDao.isSitterAvailable`. 결제(POL-11)·24h 무응답(POL-14)은 Phase 10/12 범위.

**보강(어드버서리얼 리뷰 확정 결함 수정)**: apply 시점 검사만으로는 두 신청이 모두 PENDING 인
동안 서로를 못 봐(겹치는 ACCEPTED 없음) 둘 다 통과하고, 이후 시터가 둘 다 수락하면 같은 시터·
겹치는 구간에 ACCEPTED 가 2건 생긴다(이중 예약). 따라서 **accept 확정 직전에 겹치는 ACCEPTED
예약을 재검사**하고(`existsOverlappingAccepted`, 자기 자신 제외), 같은 시터에 대한 동시 accept 는
`pg_advisory_xact_lock(sitterId)` 로 직렬화한다(`CareBookingService.accept`). 겹치면 409
`SITTER_UNAVAILABLE` 로 거절 — 스펙 accept 에러표(400/403/404)에 없는 상태코드지만, 충돌 R 의
이중 예약 방지 불변식을 지키기 위한 필요한 확장이다(요구 발명이 아니라 명시 불변식의 강제).

## 충돌 S~T — 사전 미팅/정기 돌봄 (Phase 7)

### 충돌 S — PreMeeting·Session 상태 enum: 1_spack vs 2_ddd vs DB
| 소스 | PreMeeting 상태 | Session 상태 |
|---|---|---|
| `1_spack.md` (API 응답/요청) | PENDING·ACCEPTED·COMPLETED·CANCELLED | SCHEDULED·SKIPPED·COMPLETED·CANCELLED |
| `2_ddd.md` (권위 표) | REQUESTED·CONFIRMED·CANCELLED·COMPLETED | SCHEDULED·CANCELLED·COMPLETED (**SKIPPED 없음**) |
| `V1__init_schema.sql` CHECK | PENDING·ACCEPTED·COMPLETED·CANCELLED | SCHEDULED·SKIPPED·COMPLETED·CANCELLED |

**채택: 1_spack + DB (충돌 D 계열 일관)** — API 가 실제로 주고받는 값이자 DB CHECK 제약과
일치하는 값. 특히 skip API 는 상태를 `SKIPPED` 로 바꾸는데 2_ddd 에는 SKIPPED 가 아예 없어
2_ddd 를 따르면 skip 이 불가능하다. Phase 1 에서 DB 를 이미 이 값으로 만들었고(충돌 D),
FE 가 보는 값도 이와 같아야 하므로 1_spack/DB 를 최종 채택.

### 충돌 T — 정기 돌봄 회차 생성 범위(종료일 없을 때) 미명시
`POST /recurring-carebookings` 는 endDate 를 선택값으로 두지만, skip API 가 다룰 개별 회차
(`recurring_care_booking_sessions`)를 언제·얼마나 생성하는지 스펙에 없다.

**채택: 신청 시 반복 요일마다 회차를 즉시 생성하되, 생성 지평은 endDate 유무와 무관하게
최대 startDate+90일로 상한**(`OPEN_ENDED_HORIZON_DAYS`). endDate 가 지평보다 가까우면 endDate 까지만.
무한/장기 정기의 회차를 무한 생성하면 단일 다중행 INSERT 의 바인드 파라미터가 PostgreSQL 한도
(65535)를 넘어 요청이 500 으로 실패하므로(어드버서리얼 리뷰 확정 결함) 유한 지평으로 제한했다.
지평 너머 연장 생성·주간 자동 결제(POL-05)는 스케줄러(Phase 10/12) 몫.
결제(POL-05, 500 PAYMENT_FAILED)는 결제 서비스가 없는 현재 미연동 — paymentMethodId 는 보관만.

## 충돌 U~V — 체크인/아웃·산책 기록 (Phase 9)

### 충돌 U — GET .../walks 에 '산책 없음' 응답이 정의되지 않음
`GET /carebookings/{id}/walks` 응답 필드(walkId, startTime, endTime, pathPoints)는 모두 필수(O)이고
에러는 401/403/404(BOOKING_NOT_FOUND)뿐이라, 예약은 있으나 산책 기록이 없을 때의 응답이 없다.

**채택: 200 + 빈 응답**(walkId=null, pathPoints=[]) 으로 처리. 산책은 아직 없을 수 있는 정상 상태이지
에러가 아니므로 404 로 두지 않는다. FE 는 walkId=null 을 '아직 산책 없음'으로 표시한다.
응답은 한 예약의 **가장 최근 산책 1건**(스펙 응답이 단수 객체이므로).

### 충돌 V — 산책 GPS/백그라운드 위치추적은 모바일 네이티브 전제 (모바일 웹 범위 밖)
Task 9.3 대상 스킬 `mobile/ForegroundService-*`, `mobile/ActivityCompat-permissions-*` 는 안드로이드
네이티브 백그라운드 위치 서비스 규약이다. 우리는 **모바일 웹**(DEC-05)이라 백그라운드 위치추적·포그라운드
서비스가 성립하지 않는다.

**채택**: 체크인/체크아웃은 완전 구현. 산책은 웹에서 가능한 범위로 — 시작/종료 버튼 + 브라우저
Geolocation(watchPosition)으로 좌표 수집, 종료 시 좌표를 walks/end 로 전송. 경로 '지도' 조회는
외부 지도 타일이 아티팩트 CSP/설계 범위 밖이라 좌표 목록·요약으로 표시(지도 이미지 mapImageUrl 은
생성 기능 부재로 null). PostGIS 는 종료 시 총 거리(ST_Length geography) 계산에 활용(스킬 규칙 1).
