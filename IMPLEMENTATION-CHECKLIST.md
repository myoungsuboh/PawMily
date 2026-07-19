# ✅ IMPLEMENTATION-CHECKLIST — 펫돌봄

> 이 목록은 설계 그래프에서 **기계적으로 생성**되었습니다 — 명세 요약 과정의 누락이 없습니다.
> 
> **사용법 (AI 에이전트 필독):** 구현이 끝났다고 판단되면 이 파일의 각 항목을 실제 코드와
> 대조해 `- [x]` 로 바꾸고, 항목 끝 `←구현위치:` 뒤에 **실제 파일 경로**를 적으세요.
> 경로를 적은 파일은 실제로 **열어서 확인**하세요 — 열 수 없는 경로는 거짓 체크입니다.
> 경로를 적을 수 없는 항목은 **미구현**입니다 — 구현한 뒤 다시 대조하세요.
> **모든 항목(152개)이 [x] 가 될 때까지 이 루프를 반복**한 뒤에만 완료를 보고하세요.
> 
> ⚠️ **스펙 갭 5건**: ⚠️ 표시 항목은 설계에 스키마(요청/응답/속성)·담당 서비스·정책 내용이 비어 있습니다.
> **추측으로 채우지 마세요** — 해당 Phase 의 STOP 보고에서 사용자에게 확인을 받은 뒤 구현하세요.

## APIs (35)
- [ ] `POST /api/v1/pets` — 펫 프로필 등록 [→ 돌봄 진행 서비스]  ←구현위치: 
- [ ] `PATCH /api/v1/pets/{petId}` — 펫 프로필 수정 [→ 결제 정산 서비스]  ←구현위치: 
- [x] `POST /api/v1/careschedules` — 돌봄 일정 등록 [→ 돌봄 진행 서비스]  ←구현위치: BE/care-schedule-service/.../controller/CareScheduleController.java, service/CareScheduleService.java
- [ ] `GET /api/v1/sitters` — 시터 검색 [→ 시터 관리 서비스]  ←구현위치: 
- [ ] `GET /api/v1/sitters/{sitterId}` — 시터 프로필 조회 [→ 시터 관리 서비스]  ←구현위치: 
- [x] `POST /api/v1/carebookings` — 돌봄 신청 [→ 돌봄 진행 서비스]  ←구현위치: BE/care-booking-service/.../controller/CareBookingController.java, service/CareBookingService.java
- [x] `PATCH /api/v1/carebookings/{bookingId}/accept` — 돌봄 매칭 확정 (시터 수락) [→ 결제 정산 서비스] ⚠️요청스펙미정(본문없음으로 확정)  ←구현위치: BE/care-booking-service/.../controller/CareBookingController.java (accept), service/CareBookingService.java (CAS+이중예약방지)
- [x] `POST /api/v1/carebookings/{bookingId}/dailylogs` — 돌봄일지 작성 [→ 돌봄 진행 서비스]  ←구현위치: BE/care-progress-service/.../controller/DailyLogController.java, service/DailyLogService.java (sitterId·petId 는 예약에서 파생; 타임라인에 DAILY_LOG 로 반영)
- [ ] `POST /api/v1/carebookings/{bookingId}/reviews` — 돌봄 후기 작성 [→ 돌봄 진행 서비스]  ←구현위치: 
- [x] `POST /api/v1/carebookings/{bookingId}/checkin` — 돌봄 체크인 [→ 돌봄 진행 서비스] ⚠️본문없음 확정  ←구현위치: BE/care-progress-service/.../controller/CheckinController.java, service/CheckinService.java
- [x] `POST /api/v1/carebookings/{bookingId}/checkout` — 돌봄 체크아웃 [→ 돌봄 진행 서비스] ⚠️본문없음  ←구현위치: BE/care-progress-service/.../service/CheckinService.java (POL-08 체크인 선행 강제)
- [x] `GET /api/v1/carebookings/{bookingId}/timeline` — 돌봄 상세 타임라인 조회 [→ 돌봄 예약 서비스]  ←구현위치: BE/care-booking-service/.../controller/CareBookingController.java (timeline); 원천(체크인/일지)은 Phase 8/9 에서 채워짐
- [x] `GET /api/v1/carebookings/{bookingId}/walks` — 산책 경로 조회 [→ 돌봄 진행 서비스]  ←구현위치: BE/care-progress-service/.../controller/WalkController.java (최근 산책 1건; 없으면 200 빈응답 충돌 U)
- [x] `POST /api/v1/carebookings/{bookingId}/walks/end` — 산책 경로 기록 종료 [→ 돌봄 예약 서비스]  ←구현위치: BE/care-progress-service/.../service/WalkService.java (좌표 저장 + PostGIS ST_Length 거리계산; 소유서비스=돌봄 진행)
- [x] `POST /api/v1/carebookings/{bookingId}/walks/start` — 산책 경로 기록 시작 [→ 사용자 인증 서비스] ⚠️본문없음  ←구현위치: BE/care-progress-service/.../service/WalkService.java (IN_PROGRESS 생성; 소유서비스=돌봄 진행 재배정)
- [ ] `GET /api/v1/carebookings/{bookingId}/dailysummary` — 일일 돌봄 요약 카드 조회 [→ 시터 관리 서비스]  ←구현위치: 
- [ ] `PATCH /api/v1/carebookings/{bookingId}/dailysummary/sendtime` — 일일 돌봄 요약 카드 발송 시간 변경 [→ 결제 정산 서비스]  ←구현위치: 
- [ ] `POST /api/v1/sitters/registrations` — 시터 등록 신청 [→ 돌봄 예약 서비스]  ←구현위치: 
- [ ] `PATCH /api/v1/sitters/{sitterId}/status` — 시터 심사 상태 변경 (운영팀) [→ 시터 관리 서비스]  ←구현위치: 
- [ ] `POST /api/v1/auth/social/google/login` — 소셜 로그인 (Google) [→ 시터 관리 서비스]  ←구현위치: 
- [ ] `POST /api/v1/auth/social/kakao/login` — 소셜 로그인 (Kakao) [→ 돌봄 예약 서비스]  ←구현위치: 
- [ ] `PUT /api/v1/users/{userId}/role` — 사용자 역할 선택 [→ 돌봄 예약 서비스]  ←구현위치: 
- [x] `POST /api/v1/carebookings/{bookingId}/premeetings` — 사전 미팅 예약 [→ 사용자 인증 서비스]  ←구현위치: BE/care-booking-service/.../controller/PreMeetingController.java, service/PreMeetingService.java (애그리거트 소유 기준 재배정)
- [x] `PATCH /api/v1/premeetings/{meetingId}/status` — 사전 미팅 상태 변경 (시터 수락/거절) [→ 돌봄 예약 서비스]  ←구현위치: BE/care-booking-service/.../controller/PreMeetingController.java (updateStatus, CAS PENDING→ACCEPTED|CANCELLED)
- [ ] `GET /api/v1/users/{userId}/dashboard/owner` — 보호자 대시보드 조회 [→ 펫 관리 서비스]  ←구현위치: 
- [ ] `GET /api/v1/users/{userId}/dashboard/sitter` — 시터 대시보드 조회 [→ 펫 관리 서비스]  ←구현위치: 
- [ ] `POST /api/v1/payments` — 돌봄비 결제 [→ 시터 관리 서비스]  ←구현위치: 
- [ ] `POST /api/v1/payments/{paymentId}/settle` — 돌봄비 정산 [→ 돌봄 예약 서비스] ⚠️요청스펙미정  ←구현위치: 
- [ ] `POST /api/v1/carebookings/{bookingId}/cancel` — 돌봄 취소 [→ 시터 관리 서비스]  ←구현위치: 
- [ ] `GET /api/v1/sitters/{sitterId}/earnings` — 시터 수입 및 정산 내역 조회 [→ 돌봄 일정 서비스]  ←구현위치: 
- [ ] `POST /api/v1/carebookings/{bookingId}/disputes` — 분쟁 접수 [→ 돌봄 진행 서비스]  ←구현위치: 
- [ ] `PATCH /api/v1/disputes/{disputeId}/status` — 분쟁 상태 변경 (운영팀) [→ 분쟁 관리 서비스]  ←구현위치: 
- [ ] `GET /api/v1/users/{userId}/favorite-sitters` — 단골 시터 목록 조회 [→ 돌봄 예약 서비스]  ←구현위치: 
- [x] `POST /api/v1/recurring-carebookings` — 정기 돌봄 서비스 신청 [→ 사용자 인증 서비스]  ←구현위치: BE/care-booking-service/.../controller/RecurringCareBookingController.java, service/RecurringCareBookingService.java (반복요일마다 회차 생성; 결제는 Phase 10)
- [x] `PATCH /api/v1/recurring-carebookings/{recurringBookingId}/sessions/{sessionId}/skip` — 정기 돌봄 회차 건너뛰기 [→ 분쟁 관리 서비스]  ←구현위치: BE/care-booking-service/.../service/RecurringCareBookingService.java (skipSession, CAS SCHEDULED→SKIPPED)

## Entities (20)
- [ ] Entity `AuthToken` (속성 5개)  ←구현위치: 
- [x] Entity `CareBooking` (속성 13개)  ←구현위치: BE/care-booking-service/.../domain/CareBooking.java (+CareType, BookingStatus), 테이블 care_bookings (V1)
- [x] Entity `CareSchedule` (속성 9개)  ←구현위치: BE/care-schedule-service/.../domain/CareSchedule.java (+ScheduleType), 테이블 care_schedules (V1)
- [x] Entity `CheckinCheckoutRecord` (속성 5개)  ←구현위치: BE/care-progress-service/.../domain/CheckinCheckoutRecord.java (+CheckType), 테이블 checkin_checkout_records (V1)
- [x] Entity `DailyLog` (속성 7개)  ←구현위치: BE/care-progress-service/.../domain/DailyLog.java, 테이블 daily_logs (V1)
- [ ] Entity `DailySummary` (속성 11개)  ←구현위치: 
- [ ] Entity `Dispute` (속성 8개)  ←구현위치: 
- [ ] Entity `Notification` (속성 6개)  ←구현위치: 
- [ ] Entity `Payment` (속성 10개)  ←구현위치: 
- [ ] Entity `Pet` (속성 13개)  ←구현위치: 
- [x] Entity `PreMeeting` (속성 6개)  ←구현위치: BE/care-booking-service/.../domain/PreMeeting.java (+PreMeetingStatus), 테이블 pre_meetings (V1)
- [x] Entity `RecurringCareBooking` (속성 12개)  ←구현위치: BE/care-booking-service/.../domain/RecurringCareBooking.java (+RecurringStatus, repeatDays 3NF), 테이블 recurring_care_bookings (V1)
- [x] Entity `RecurringCareBookingSession` (속성 6개)  ←구현위치: BE/care-booking-service/.../domain/RecurringCareBookingSession.java (+SessionStatus), 테이블 recurring_care_booking_sessions (V1)
- [ ] Entity `Refund` (속성 7개)  ←구현위치: 
- [ ] Entity `Review` (속성 7개)  ←구현위치: 
- [ ] Entity `Settlement` (속성 6개)  ←구현위치: 
- [ ] Entity `Sitter` (속성 11개)  ←구현위치: 
- [ ] Entity `User` (속성 6개)  ←구현위치: 
- [x] Entity `WalkPathPoint` (속성 5개)  ←구현위치: BE/care-progress-service/.../domain/WalkPathPoint.java, 테이블 walk_path_points (V1)
- [x] Entity `WalkRecord` (속성 7개)  ←구현위치: BE/care-progress-service/.../domain/WalkRecord.java (+WalkStatus), 테이블 walk_records (V1)

## Policies (비즈니스 규칙) (17)
- [ ] Policy `POL-01` — 서비스는 연중무휴 99.9%의 가용성을 보장해야 한다.  ←구현위치: 
- [ ] Policy `POL-02` — 돌봄 시작 24시간 이내에 보호자가 취소하면 돌봄비의 절반을 환불해야 한다.  ←구현위치: 
- [ ] Policy `POL-03` — 돌봄 시작 24시간 전까지 보호자가 취소하면 전액을 환불해야 한다.  ←구현위치: 
- [ ] Policy `POL-04` — 시터가 돌봄을 취소하면 언제든 보호자에게 전액을 환불하고, 같은 날짜에 가능한 다른 시터를 추천해야 한다.  ←구현위치: 
- [ ] Policy `POL-05` — 정기 돌봄 결제는 매주 자동으로 등록된 결제 수단으로 이루어져야 한다.  ←구현위치: 
- [ ] Policy `POL-06` — 과거 날짜로 일정을 등록하려 하거나, 필수 정보(일정 종류, 날짜)가 누락되면 저장 요청을 거부해야 한다.  ←구현위치: 
- [ ] Policy `POL-07` — 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우 중복 등록을 방지해야 한다.  ←구현위치: 
- [ ] Policy `POL-08` — 체크인 기록 없이 체크아웃을 시도하면 오류 메시지를 표시하고 체크아웃을 거부해야 한다.  ←구현위치: 
- [ ] Policy `POL-09` — 펫 프로필 등록 및 수정 시 모든 필수 정보(이름, 종, 생년월일)가 유효하게 입력되지 않으면 저장 요청을 거부해야 한다.  ←구현위치: 
- [ ] Policy `POL-10` — 네트워크 지연 시 로딩 스피너를 표시해야 한다.  ←구현위치: 
- [ ] Policy `POL-11` — 돌봄 신청 시 결제가 완료되지 않으면 예약이 확정되지 않도록 해야 한다.  ←구현위치: 
- [ ] Policy `POL-12` — 분쟁이 접수된 돌봄 건에 대해서는 해당 시터의 정산 지급을 일시적으로 보류해야 한다.  ←구현위치: 
- [ ] Policy `POL-13` — 산책 경로 기록은 산책 시작·종료 버튼을 눌렀을 때만 활성화되어야 한다.  ←구현위치: 
- [ ] Policy `POL-14` — 시터가 하루(24시간) 이내에 돌봄 신청에 응답이 없을 경우 보호자에게 '다른 시터도 찾아보세요' 알림을 발송해야 한다.  ←구현위치: 
- [ ] Policy `POL-15` — 이미지 업로드 실패 시 재시도 옵션을 제공해야 한다.  ←구현위치: 
- [ ] Policy `POL-19` — 모든 데이터 전송 시 HTTPS를 사용해야 한다.  ←구현위치: 
- [ ] Policy `POL-20` — 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.  ←구현위치: 

## Policies — NFR (성능·비기능 규칙) (3)
> 아래 NFR 항목은 단일 구현 파일이 아니라 **검증 방법/증거**(부하테스트 명령·모니터링 설정·측정 문서 경로)를 마커 뒤에 적으세요 — 파일 경로 강요는 거짓 체크를 유도합니다.
- [ ] Policy `POL-16` — 모든 API 응답은 2초 이내에 이루어져야 한다 (90th percentile 기준).  ←구현위치: 
- [ ] Policy `POL-17` — 시터 검색 시 조건에 맞는 시터 목록을 2초 이내에 표시해야 한다.  ←구현위치: 
- [ ] Policy `POL-18` — 펫 프로필 화면에 업데이트된 정보를 1초 이내에 표시해야 한다.  ←구현위치: 

## Screens (화면) (16)
- [ ] Screen `결제` (`/payment`) (→ API: API-19)  ←구현위치: 
- [ ] Screen `로그인/가입` (`/auth/login`) (→ API: API-26, API-25, API-34)  ←구현위치: 
- [ ] Screen `마이 펫` (`/my-pets`) (→ API: API-30, API-10)  ←구현위치: 
- [ ] Screen `보호자 메인` (`/owner/dashboard`) (→ API: API-01)  ←구현위치: 
- [x] Screen `사전 미팅 예약` (`/carebookings/{bookingId}/premeeting`) (→ API: API-29, API-20)  ←구현위치: FE/web/src/views/PreMeetingView.vue (POST .../premeetings — 화면설명 기준 재배정, 충돌 A-2: 실제 API-23)
- [ ] Screen `서비스 인트로` (`/intro`)  ←구현위치: 
- [ ] Screen `시터 검색` (`/sitter/search`) (→ API: API-04)  ←구현위치: 
- [ ] Screen `시터 등록 및 심사` (`/sitter/registration`) (→ API: API-24, API-33)  ←구현위치: 
- [ ] Screen `시터 마이페이지` (`/sitter/mypage`) (→ API: API-03)  ←구현위치: 
- [ ] Screen `시터 메인` (`/sitter/dashboard`) (→ API: API-02)  ←구현위치: 
- [ ] Screen `시터 프로필 상세` (`/sitter/{sitterId}/profile`) (→ API: API-12, API-05)  ←구현위치: 
- [ ] Screen `단골 시터 목록` (`/favorite-sitters`) (→ API: API-06)  ←구현위치: 
- [x] Screen `돌봄 신청` (`/carebookings/apply`) (→ API: API-12)  ←구현위치: FE/web/src/views/CareBookingApplyView.vue (POST /carebookings — 화면설명 기준 재배정, 충돌 A 계열)
- [~] Screen `돌봄 상세` (`/carebookings/{bookingId}/detail`) (→ API: API-16, API-09, API-15, API-08, API-14, API-23, API-13, API-18, API-22, API-17, API-07)  ←구현위치: FE/web/src/views/CareBookingDetailView.vue (진행중=타임라인·수락·사전미팅·돌봄일지 작성/조회 API-12/07/08; 산책·요약·분쟁 등 나머지는 Phase 9~11)
- [x] Screen `돌봄 일정` (`/care-schedules`) (→ API: API-11)  ←구현위치: FE/web/src/views/CareScheduleView.vue (POST /careschedules — 화면설명 기준 재배정; 목록조회 API 는 스펙 부재)
- [x] Screen `정기 돌봄 설정` (`/recurring-carebookings/settings`) (→ API: API-21, API-32)  ←구현위치: FE/web/src/views/RecurringSettingsView.vue (POST /recurring-carebookings — 화면설명 기준 재배정, 충돌 A-2: 실제 API-34)

## Aggregates (정합성 경계) (11)
- [ ] Aggregate `Payment` (불변식 2개) [→ 결제 정산 서비스]  ←구현위치: 
- [x] Aggregate `CareBooking` (불변식 2개) [→ 돌봄 예약 서비스]  ←구현위치: BE/care-booking-service (startDate<=endDate DB CHECK; 이중 예약 방지 accept 재검사+자문잠금)
- [x] Aggregate `RecurringCareBooking` (불변식 2개) [→ 돌봄 예약 서비스]  ←구현위치: BE/care-booking-service (repeatDays 비어있지 않음, status ACTIVE 로 생성; 회차 SCHEDULED 자동 생성)
- [x] Aggregate `CareSchedule` (불변식 2개) [→ 돌봄 일정 서비스]  ←구현위치: BE/care-schedule-service (미래 날짜 POL-06, 반복 종료일 > 시작일)
- [x] Aggregate `DailyLog` (불변식 2개) [→ 돌봄 진행 서비스]  ←구현위치: BE/care-progress-service (memo NOT NULL, careBookingId NOT NULL — DB NOT NULL 제약으로 강제)
- [x] Aggregate `WalkRecord` (불변식 2개) [→ 돌봄 진행 서비스]  ←구현위치: BE/care-progress-service (startTime<=endTime DB CHECK; 종료 시 좌표 비어있지않음 @NotEmpty)
- [ ] Aggregate `Dispute` (불변식 2개) [→ 분쟁 관리 서비스]  ←구현위치: 
- [ ] Aggregate `Pet` (불변식 4개) [→ 펫 관리 서비스]  ←구현위치: 
- [ ] Aggregate `User` (불변식 2개) [→ 사용자 인증 서비스]  ←구현위치: 
- [ ] Aggregate `Sitter` (불변식 2개) [→ 시터 관리 서비스]  ←구현위치: 
- [ ] Aggregate `Notification` (불변식 3개) [→ 알림 워커]  ←구현위치: 

## Domain Entities (데이터 모델) (9)
- [ ] Domain Entity `Refund` (속성 6개)  ←구현위치: 
- [ ] Domain Entity `Settlement` (속성 6개)  ←구현위치: 
- [x] Domain Entity `PreMeeting` (속성 6개)  ←구현위치: BE/care-booking-service/.../domain/PreMeeting.java (CareBooking 애그리거트 소속)
- [ ] Domain Entity `Review` (속성 7개)  ←구현위치: 
- [x] Domain Entity `RecurringCareBookingSession` (속성 5개)  ←구현위치: BE/care-booking-service/.../domain/RecurringCareBookingSession.java (RecurringCareBooking 애그리거트 소속)
- [x] Domain Entity `CheckinCheckoutRecord` (속성 6개)  ←구현위치: BE/care-progress-service/.../domain/CheckinCheckoutRecord.java
- [ ] Domain Entity `DailySummary` (속성 9개)  ←구현위치: 
- [x] Domain Entity `WalkPathPoint` (속성 5개)  ←구현위치: BE/care-progress-service/.../domain/WalkPathPoint.java
- [ ] Domain Entity `AuthToken` (속성 5개)  ←구현위치: 

## Domain Events (28)
- [ ] Domain Event `PetProfileRegistered`  ←구현위치: 
- [ ] Domain Event `PetProfileUpdated`  ←구현위치: 
- [ ] Domain Event `CareScheduleCreated`  ←구현위치: 
- [ ] Domain Event `CareScheduleNotificationSent`  ←구현위치: 
- [ ] Domain Event `CareBookingConfirmed`  ←구현위치: 
- [ ] Domain Event `CareBookingRequested`  ←구현위치: 
- [ ] Domain Event `SitterNoResponse`  ←구현위치: 
- [ ] Domain Event `DailyLogSubmitted`  ←구현위치: 
- [ ] Domain Event `CheckinRecorded`  ←구현위치: 
- [ ] Domain Event `CheckoutRecorded`  ←구현위치: 
- [ ] Domain Event `WalkEnded`  ←구현위치: 
- [ ] Domain Event `WalkStarted`  ←구현위치: 
- [ ] Domain Event `DailySummaryGenerated`  ←구현위치: 
- [ ] Domain Event `SitterApproved`  ←구현위치: 
- [ ] Domain Event `SitterRegistered`  ←구현위치: 
- [ ] Domain Event `UserLoggedIn`  ←구현위치: 
- [ ] Domain Event `UserRoleSelected`  ←구현위치: 
- [ ] Domain Event `PreMeetingConfirmed`  ←구현위치: 
- [ ] Domain Event `PreMeetingRequested`  ←구현위치: 
- [ ] Domain Event `PaymentProcessed`  ←구현위치: 
- [ ] Domain Event `SettlementPaid`  ←구현위치: 
- [ ] Domain Event `CareBookingCancelledByPetOwner`  ←구현위치: 
- [ ] Domain Event `CareBookingCancelledBySitter`  ←구현위치: 
- [ ] Domain Event `RefundIssued`  ←구현위치: 
- [ ] Domain Event `DisputeFiled`  ←구현위치: 
- [ ] Domain Event `SettlementWithheld`  ←구현위치: 
- [ ] Domain Event `RecurringCareBookingCreated`  ←구현위치: 
- [ ] Domain Event `RecurringCareSessionUnavailable`  ←구현위치: 

## Services / Databases (13)
- [ ] Service `모바일 앱 프론트엔드` (Native (iOS/Android))  ←구현위치: 
- [ ] Service `모바일 웹 프론트엔드` (Vue.js)  ←구현위치: 
- [ ] Service `결제 정산 서비스` (Spring Boot)  ←구현위치: 
- [ ] Service `돌봄 예약 서비스` (Spring Boot)  ←구현위치: 
- [ ] Service `돌봄 일정 서비스` (Spring Boot)  ←구현위치: 
- [ ] Service `돌봄 진행 서비스` (Spring Boot)  ←구현위치: 
- [ ] Service `분쟁 관리 서비스` (Spring Boot)  ←구현위치: 
- [ ] Service `사용자 인증 서비스` (Spring Boot)  ←구현위치: 
- [ ] Service `시터 관리 서비스` (Spring Boot)  ←구현위치: 
- [ ] Service `펫 관리 서비스` (Spring Boot)  ←구현위치: 
- [ ] Service `알림 워커` (Spring Boot)  ←구현위치: 
- [ ] Database `주 데이터베이스` (PostgreSQL)  ←구현위치: 
- [ ] Database `캐시 및 실시간 데이터 저장소` (Redis)  ←구현위치: 
