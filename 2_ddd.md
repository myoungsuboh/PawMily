0. 명세 충실도 (Lineage Health)
- Aggregate ↔ Story 매핑: 11 / 11 (100%)
- Event ↔ Story 매핑: 28 / 28 (100%)
- **Aggregate invariants 명시**: 11 / 11 (100%) (도메인 규칙)
- **DomainEntity attributes 명시**: 9 / 9 (100%) (필드 schema)
- **DomainEvent payload 명시**: 28 / 28 (100%) (핸들러 데이터)
- Lineage confidence 분포: direct: 17, inferred: 3, none: 0

1. Domain Overview
- 결제 정산 컨텍스트 (CTX-01): 돌봄 서비스 결제, 환불, 시터 정산 등 재정 관련 비즈니스 로직을 담당하는 컨텍스트.
- 돌봄 예약 컨텍스트 (CTX-02): 펫시터 검색, 돌봄 신청, 매칭 확정, 사전 미팅, 정기 돌봄 예약 등 돌봄 서비스 예약 과정을 관리하는 컨텍스트.
- 돌봄 일정 컨텍스트 (CTX-03): 펫의 건강 관리 및 일상 돌봄 일정을 등록하고 관리하는 컨텍스트.
- 돌봄 진행 컨텍스트 (CTX-04): 돌봄 과정 중 발생하는 체크인/체크아웃, 돌봄일지 작성, 산책 기록 등 실제 돌봄 활동을 관리하는 컨텍스트.
- 분쟁 관리 컨텍스트 (CTX-05): 돌봄 과정에서 발생하는 분쟁을 접수하고 중재하는 컨텍스트.
- 사용자 컨텍스트 (CTX-06): 사용자 계정, 인증, 역할 관리 등 사용자 관련 비즈니스 로직을 담당하는 컨텍스트.
- 시터 관리 컨텍스트 (CTX-07): 펫시터의 등록, 심사, 프로필 관리 등 시터 관련 비즈니스 로직을 담당하는 컨텍스트.
- 알림 컨텍스트 (CTX-08): 시스템 내에서 발생하는 다양한 알림을 생성하고 발송하는 컨텍스트.
- 펫 관리 컨텍스트 (CTX-09): 펫의 프로필 정보, 건강 기록 등 펫 관련 데이터를 관리하는 컨텍스트.

2. Bounded Context별 상세
### 결제 정산 컨텍스트
- **책임 범위**: 돌봄 서비스 결제, 환불, 시터 정산 등 재정 관련 비즈니스 로직을 담당하는 컨텍스트.

#### Aggregates
- **`Payment`** (ID: `AGG-01`)
  - 책임: 돌봄 서비스 결제 정보를 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_09_1: "결제 금액을 안전하게 보관하고 예약 상태를 '결제 완료'로 변경"
  - **도메인 규칙 (Invariants)**:
    - `` `amount > 0` ``
    - `` `status in {PENDING, COMPLETED, CANCELLED, REFUNDED}` ``
  - 소속 Domain Entities: Refund, Settlement
  - 발행 Domain Events: PaymentProcessed, RefundIssued, SettlementPaid, SettlementWithheld

#### Domain Entities
- **`Refund`** (ID: `DENT-01`, 소속 Aggregate: `Payment`)
  - 설명: 돌봄 취소 시 발생하는 환불 정보.
  - PRD 추적성: confidence: direct
    - `related_stories`:
      - story_09_2: "정해진 환불 규정에 따라 돌봄비를 환불"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | paymentId | uuid | true |  |  |
    | amount | integer | true | >0 | 환불 금액 |
    | status | enum | true | enum: PENDING|COMPLETED|FAILED | 환불 처리 상태 |
    | refundPolicy | string | true |  | 적용된 환불 정책 (예: 전액 환불, 50% 환불) |
    | refundedAt | datetime | false |  |  |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

- **`Settlement`** (ID: `DENT-02`, 소속 Aggregate: `Payment`)
  - 설명: 시터에게 지급되는 정산 내역 정보.
  - PRD 추적성: confidence: direct
    - `related_stories`:
      - story_09_1: "보관된 금액을 시터에게 정산하여 지급"
      - story_09_3: "이번 달 수입과 지급 예정 금액을 확인"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | paymentId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | amount | integer | true | >0 | 정산 금액 |
    | status | enum | true | enum: PENDING|PAID|WITHHELD | 정산 처리 상태 |
    | paidAt | datetime | false |  |  |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

#### Domain Events
- **`PaymentProcessed`** (ID: `EVT-20`)
  - 설명: 돌봄비 결제가 성공적으로 처리됨.
  - 발행 Aggregate: `Payment`
  - 트리거 Story: `Story-09.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | paymentId | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | amount | integer | true |  |  |
    | paidAt | datetime | true |  |  |

- **`RefundIssued`** (ID: `EVT-24`)
  - 설명: 돌봄 취소로 인해 환불이 처리됨.
  - 발행 Aggregate: `Payment`
  - 트리거 Story: `Story-09.2`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | refundId | uuid | true |  |  |
    | paymentId | uuid | true |  |  |
    | amount | integer | true |  |  |
    | issuedAt | datetime | true |  |  |

- **`SettlementPaid`** (ID: `EVT-21`)
  - 설명: 돌봄 완료 후 시터에게 정산 금액이 지급됨.
  - 발행 Aggregate: `Payment`
  - 트리거 Story: `Story-09.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | settlementId | uuid | true |  |  |
    | paymentId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | amount | integer | true |  |  |
    | paidAt | datetime | true |  |  |

- **`SettlementWithheld`** (ID: `EVT-26`)
  - 설명: 분쟁 접수로 인해 시터 정산 지급이 보류됨.
  - 발행 Aggregate: `Payment`
  - 트리거 Story: `Story-11.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | settlementId | uuid | true |  |  |
    | disputeId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | withheldAt | datetime | true |  |  |

### 돌봄 예약 컨텍스트
- **책임 범위**: 펫시터 검색, 돌봄 신청, 매칭 확정, 사전 미팅, 정기 돌봄 예약 등 돌봄 서비스 예약 과정을 관리하는 컨텍스트.

#### Aggregates
- **`CareBooking`** (ID: `AGG-02`)
  - 책임: 펫 보호자와 시터 간의 돌봄 예약 정보를 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_09_1: "돌봄비 결제 및 정산"
      - story_03_3: "돌봄 신청 및 매칭 확정"
      - story_07_1: "사전 미팅 예약"
  - **도메인 규칙 (Invariants)**:
    - `` `status in {REQUESTED, CONFIRMED, CANCELLED, COMPLETED, DISPUTED}` ``
    - `` `startDate <= endDate` ``
  - 소속 Domain Entities: PreMeeting, Review
  - 발행 Domain Events: CareBookingCancelledByPetOwner, CareBookingCancelledBySitter, CareBookingConfirmed, CareBookingRequested, PreMeetingConfirmed, PreMeetingRequested, SitterNoResponse

- **`RecurringCareBooking`** (ID: `AGG-03`)
  - 책임: 매주 반복되는 정기 돌봄 예약 정보를 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_12_2: "매주 특정 요일에 반복되는 정기 돌봄을 신청"
  - **도메인 규칙 (Invariants)**:
    - `` `status in {ACTIVE, CANCELLED}` ``
    - `` `repeatDays is not empty` ``
  - 소속 Domain Entities: RecurringCareBookingSession
  - 발행 Domain Events: RecurringCareBookingCreated, RecurringCareSessionUnavailable

#### Domain Entities
- **`PreMeeting`** (ID: `DENT-03`, 소속 Aggregate: `CareBooking`)
  - 설명: 돌봄 확정 전 시터와 보호자 간의 사전 미팅 예약 정보.
  - PRD 추적성: confidence: direct
    - `related_stories`:
      - story_07_1: "시터와 반려동물이 미리 만날 수 있는 사전 산책 미팅을 예약"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | petOwnerId | uuid | true |  |  |
    | meetingDateTime | datetime | true |  |  |
    | status | enum | true | enum: REQUESTED|CONFIRMED|CANCELLED|COMPLETED | 미팅 상태 |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

- **`RecurringCareBookingSession`** (ID: `DENT-05`, 소속 Aggregate: `RecurringCareBooking`)
  - 설명: 정기 돌봄 예약의 개별 회차 정보.
  - PRD 추적성: confidence: inferred ⚠️ 추정(검증 필요)
    - `related_stories`:
      - story_12_3: "정기 돌봄 중 특정 회차에 돌봄이 불가능할 경우"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | recurringCareBookingId | uuid | true |  |  |
    | sessionDate | date | true |  |  |
    | status | enum | true | enum: SCHEDULED|CANCELLED|COMPLETED | 회차 상태 |
    | sitterUnavailable | boolean | true |  | 시터가 해당 회차에 돌봄 불가능 여부 |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

- **`Review`** (ID: `DENT-04`, 소속 Aggregate: `CareBooking`)
  - 설명: 펫 보호자가 시터에게 작성하는 후기 정보.
  - PRD 추적성: confidence: direct
    - `related_stories`:
      - story_04_2: "시터에 대한 후기를 작성"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | petOwnerId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | rating | integer | true | min:1, max:5 | 별점 (1~5점) |
    | comment | string | false | maxLength:500 | 후기 내용 |
    | createdAt | datetime | true |  |  |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

#### Domain Events
- **`CareBookingCancelledByPetOwner`** (ID: `EVT-22`)
  - 설명: 보호자가 돌봄을 취소함.
  - 발행 Aggregate: `CareBooking`
  - 트리거 Story: `Story-09.2`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | careBookingId | uuid | true |  |  |
    | petOwnerId | uuid | true |  |  |
    | cancelledAt | datetime | true |  |  |
    | refundAmount | integer | true |  |  |

- **`CareBookingCancelledBySitter`** (ID: `EVT-23`)
  - 설명: 시터가 돌봄을 취소함.
  - 발행 Aggregate: `CareBooking`
  - 트리거 Story: `Story-09.2`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | careBookingId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | cancelledAt | datetime | true |  |  |
    | refundAmount | integer | true |  |  |

- **`CareBookingConfirmed`** (ID: `EVT-05`)
  - 설명: 시터가 돌봄 신청을 수락하여 매칭이 확정됨.
  - 발행 Aggregate: `CareBooking`
  - 트리거 Story: `Story-03.3`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | careBookingId | uuid | true |  |  |
    | petOwnerId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | status | string | true |  |  |

- **`CareBookingRequested`** (ID: `EVT-06`)
  - 설명: 보호자가 시터에게 돌봄을 신청함.
  - 발행 Aggregate: `CareBooking`
  - 트리거 Story: `Story-03.3`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | careBookingId | uuid | true |  |  |
    | petOwnerId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | requestedAt | datetime | true |  |  |

- **`PreMeetingConfirmed`** (ID: `EVT-18`)
  - 설명: 사전 미팅 일정이 확정됨.
  - 발행 Aggregate: `CareBooking`
  - 트리거 Story: `Story-07.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | preMeetingId | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | meetingDateTime | datetime | true |  |  |

- **`PreMeetingRequested`** (ID: `EVT-19`)
  - 설명: 보호자가 사전 미팅을 요청함.
  - 발행 Aggregate: `CareBooking`
  - 트리거 Story: `Story-07.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | preMeetingId | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | requestedAt | datetime | true |  |  |

- **`RecurringCareBookingCreated`** (ID: `EVT-27`)
  - 설명: 정기 돌봄 서비스가 신청됨.
  - 발행 Aggregate: `RecurringCareBooking`
  - 트리거 Story: `Story-12.2`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | recurringCareBookingId | uuid | true |  |  |
    | petOwnerId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | startDate | date | true |  |  |
    | repeatDays | array<string> | true |  |  |

- **`RecurringCareSessionUnavailable`** (ID: `EVT-28`)
  - 설명: 시터의 사정으로 정기 돌봄 개별 회차가 불가능해짐.
  - 발행 Aggregate: `RecurringCareBooking`
  - 트리거 Story: `Story-12.3`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | recurringCareBookingSessionId | uuid | true |  |  |
    | recurringCareBookingId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | sessionDate | date | true |  |  |
    | reason | string | true |  |  |

- **`SitterNoResponse`** (ID: `EVT-07`)
  - 설명: 시터가 돌봄 신청에 24시간 이내 응답하지 않음.
  - 발행 Aggregate: `CareBooking`
  - 트리거 Story: `Story-03.3`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | careBookingId | uuid | true |  |  |
    | petOwnerId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | noResponseAt | datetime | true |  |  |

### 돌봄 일정 컨텍스트
- **책임 범위**: 펫의 건강 관리 및 일상 돌봄 일정을 등록하고 관리하는 컨텍스트.

#### Aggregates
- **`CareSchedule`** (ID: `AGG-04`)
  - 책임: 펫의 건강 관리 및 일상 돌봄 일정을 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_02_1: "예방 접종, 산책, 급여 등의 일정을 등록"
  - **도메인 규칙 (Invariants)**:
    - `` `scheduleDate >= now (for new schedules)` ``
    - `` `type in {VACCINATION, WALK, FEEDING, ETC}` ``
  - 소속 Domain Entities: (없음)
  - 발행 Domain Events: CareScheduleCreated

#### Domain Entities
(없음)

#### Domain Events
- **`CareScheduleCreated`** (ID: `EVT-03`)
  - 설명: 새로운 돌봄 일정이 등록됨.
  - 발행 Aggregate: `CareSchedule`
  - 트리거 Story: `Story-02.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | scheduleId | uuid | true |  |  |
    | petId | uuid | true |  |  |
    | type | string | true |  |  |
    | scheduleDate | date | true |  |  |
    | scheduleTime | time | true |  |  |
    | notificationEnabled | boolean | true |  |  |

### 돌봄 진행 컨텍스트
- **책임 범위**: 돌봄 과정 중 발생하는 체크인/체크아웃, 돌봄일지 작성, 산책 기록 등 실제 돌봄 활동을 관리하는 컨텍스트.

#### Aggregates
- **`DailyLog`** (ID: `AGG-05`)
  - 책임: 펫시터가 작성하는 펫 돌봄일지 정보를 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_04_1: "펫의 사진과 짧은 메모를 포함한 돌봄일지를 작성"
  - **도메인 규칙 (Invariants)**:
    - `` `logDate is not null` ``
    - `` `careBookingId is not null` ``
  - 소속 Domain Entities: CheckinCheckoutRecord, DailySummary
  - 발행 Domain Events: CheckinRecorded, CheckoutRecorded, DailyLogSubmitted, DailySummaryGenerated

- **`WalkRecord`** (ID: `AGG-06`)
  - 책임: 펫의 산책 경로 기록 정보를 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_04_5: "GPS를 통해 산책 경로 기록을 시작"
  - **도메인 규칙 (Invariants)**:
    - `` `startTime <= endTime` ``
    - `` `pathPoints is not empty if status is COMPLETED` ``
  - 소속 Domain Entities: WalkPathPoint
  - 발행 Domain Events: WalkEnded, WalkStarted

#### Domain Entities
- **`CheckinCheckoutRecord`** (ID: `DENT-06`, 소속 Aggregate: `DailyLog`)
  - 설명: 펫시터의 돌봄 시작 및 종료 시간 기록.
  - PRD 추적성: confidence: direct
    - `related_stories`:
      - story_04_3: "앱에서 체크인/체크아웃 기능을 사용하여 시간을 기록"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | dailyLogId | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | type | enum | true | enum: CHECKIN|CHECKOUT | 기록 유형 |
    | recordedAt | datetime | true |  |  |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

- **`DailySummary`** (ID: `DENT-07`, 소속 Aggregate: `DailyLog`)
  - 설명: 하루 돌봄이 끝난 후 생성되는 요약 카드 정보.
  - PRD 추적성: confidence: direct
    - `related_stories`:
      - story_04_6: "식사, 산책, 배변, 특이사항이 요약된 카드를 자동으로 수신"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | dailyLogId | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | summaryText | string | false | maxLength:1000 | 요약 내용 |
    | mealStatus | string | false |  | 식사 상태 요약 |
    | walkStatus | string | false |  | 산책 상태 요약 |
    | poopStatus | string | false |  | 배변 상태 요약 |
    | specialNotes | string | false | maxLength:500 | 특이사항 |
    | sentAt | datetime | false |  |  |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

- **`WalkPathPoint`** (ID: `DENT-08`, 소속 Aggregate: `WalkRecord`)
  - 설명: 산책 경로를 구성하는 개별 GPS 좌표.
  - PRD 추적성: confidence: direct
    - `related_stories`:
      - story_04_5: "GPS를 통해 산책 경로 기록을 시작"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | walkRecordId | uuid | true |  |  |
    | latitude | double | true |  |  |
    | longitude | double | true |  |  |
    | timestamp | datetime | true |  |  |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

#### Domain Events
- **`CheckinRecorded`** (ID: `EVT-09`)
  - 설명: 펫시터가 돌봄 체크인을 기록함.
  - 발행 Aggregate: `DailyLog`
  - 트리거 Story: `Story-04.3`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | checkinCheckoutRecordId | uuid | true |  |  |
    | dailyLogId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | recordedAt | datetime | true |  |  |

- **`CheckoutRecorded`** (ID: `EVT-10`)
  - 설명: 펫시터가 돌봄 체크아웃을 기록함.
  - 발행 Aggregate: `DailyLog`
  - 트리거 Story: `Story-04.3`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | checkinCheckoutRecordId | uuid | true |  |  |
    | dailyLogId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | recordedAt | datetime | true |  |  |

- **`DailyLogSubmitted`** (ID: `EVT-08`)
  - 설명: 펫시터가 돌봄일지를 작성하여 전송함.
  - 발행 Aggregate: `DailyLog`
  - 트리거 Story: `Story-04.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | dailyLogId | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | petOwnerId | uuid | true |  |  |
    | submittedAt | datetime | true |  |  |

- **`DailySummaryGenerated`** (ID: `EVT-13`)
  - 설명: 하루 돌봄 요약 카드가 생성됨.
  - 발행 Aggregate: `DailyLog`
  - 트리거 Story: `Story-04.6`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | dailySummaryId | uuid | true |  |  |
    | dailyLogId | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | generatedAt | datetime | true |  |  |

- **`WalkEnded`** (ID: `EVT-11`)
  - 설명: 펫시터가 산책 기록을 종료함.
  - 발행 Aggregate: `WalkRecord`
  - 트리거 Story: `Story-04.5`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | walkRecordId | uuid | true |  |  |
    | dailyLogId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | endTime | datetime | true |  |  |
    | pathPointsCount | integer | true |  |  |

- **`WalkStarted`** (ID: `EVT-12`)
  - 설명: 펫시터가 산책 기록을 시작함.
  - 발행 Aggregate: `WalkRecord`
  - 트리거 Story: `Story-04.5`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | walkRecordId | uuid | true |  |  |
    | dailyLogId | uuid | true |  |  |
    | sitterId | uuid | true |  |  |
    | startTime | datetime | true |  |  |

### 분쟁 관리 컨텍스트
- **책임 범위**: 돌봄 과정에서 발생하는 분쟁을 접수하고 중재하는 컨텍스트.

#### Aggregates
- **`Dispute`** (ID: `AGG-07`)
  - 책임: 돌봄 과정에서 발생한 문제에 대한 분쟁 접수 정보를 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_11_1: "해당 돌봄 건에서 직접 분쟁을 접수"
  - **도메인 규칙 (Invariants)**:
    - `` `status in {PENDING, RESOLVED, REJECTED}` ``
    - `` `careBookingId is not null` ``
  - 소속 Domain Entities: (없음)
  - 발행 Domain Events: DisputeFiled

#### Domain Entities
(없음)

#### Domain Events
- **`DisputeFiled`** (ID: `EVT-25`)
  - 설명: 돌봄 과정에서 분쟁이 접수됨.
  - 발행 Aggregate: `Dispute`
  - 트리거 Story: `Story-11.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | disputeId | uuid | true |  |  |
    | careBookingId | uuid | true |  |  |
    | filedBy | uuid | true |  |  |
    | filedAt | datetime | true |  |  |

### 사용자 컨텍스트
- **책임 범위**: 사용자 계정, 인증, 역할 관리 등 사용자 관련 비즈니스 로직을 담당하는 컨텍스트.

#### Aggregates
- **`User`** (ID: `AGG-09`)
  - 책임: 서비스 사용자 계정 정보를 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_06_1: "카카오 또는 구글 계정을 통해 간편하게 인증"
      - story_06_2: "보호자 또는 시터 역할을 선택"
  - **도메인 규칙 (Invariants)**:
    - `` `email is unique` ``
    - `` `role in {PET_OWNER, SITTER, ADMIN}` ``
  - 소속 Domain Entities: AuthToken
  - 발행 Domain Events: UserLoggedIn, UserRoleSelected

#### Domain Entities
- **`AuthToken`** (ID: `DENT-09`, 소속 Aggregate: `User`)
  - 설명: 사용자 인증에 사용되는 액세스 및 리프레시 토큰 정보.
  - PRD 추적성: confidence: inferred ⚠️ 추정(검증 필요)
    - `related_stories`:
      - story_06_1: "카카오 또는 구글 계정을 통해 간편하게 인증"
  - **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | id | uuid | true |  |  |
    | userId | uuid | true |  |  |
    | accessToken | string | true |  |  |
    | refreshToken | string | true |  |  |
    | expiresAt | datetime | true |  |  |
    > 같은 엔티티가 1_spack.md 에도 있으면 속성 충돌 시 **이 표가 권위**입니다 — 1_spack.md 쪽 표는 참조용.

#### Domain Events
- **`UserLoggedIn`** (ID: `EVT-16`)
  - 설명: 사용자가 서비스에 로그인함.
  - 발행 Aggregate: `User`
  - 트리거 Story: `Story-06.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | true |  |  |
    | loginMethod | string | true |  |  |
    | loggedInAt | datetime | true |  |  |

- **`UserRoleSelected`** (ID: `EVT-17`)
  - 설명: 신규 사용자가 보호자 또는 시터 역할을 선택함.
  - 발행 Aggregate: `User`
  - 트리거 Story: `Story-06.2`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | true |  |  |
    | selectedRole | string | true |  |  |
    | selectedAt | datetime | true |  |  |

### 시터 관리 컨텍스트
- **책임 범위**: 펫시터의 등록, 심사, 프로필 관리 등 시터 관련 비즈니스 로직을 담당하는 컨텍스트.

#### Aggregates
- **`Sitter`** (ID: `AGG-10`)
  - 책임: 펫시터의 프로필 및 활동 정보를 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_05_1: "필요한 정보를 등록하고 심사를 거쳐"
  - **도메인 규칙 (Invariants)**:
    - `` `userId is unique` ``
    - `` `status in {PENDING_APPROVAL, APPROVED, REJECTED, INACTIVE}` ``
  - 소속 Domain Entities: (없음)
  - 발행 Domain Events: SitterApproved, SitterRegistered

#### Domain Entities
(없음)

#### Domain Events
- **`SitterApproved`** (ID: `EVT-14`)
  - 설명: 시터 심사가 승인되어 활동이 가능해짐.
  - 발행 Aggregate: `Sitter`
  - 트리거 Story: `Story-05.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | true |  |  |
    | userId | uuid | true |  |  |
    | approvedAt | datetime | true |  |  |

- **`SitterRegistered`** (ID: `EVT-15`)
  - 설명: 펫시터 지망생이 시터로 등록됨.
  - 발행 Aggregate: `Sitter`
  - 트리거 Story: `Story-05.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | true |  |  |
    | userId | uuid | true |  |  |
    | registeredAt | datetime | true |  |  |

### 알림 컨텍스트
- **책임 범위**: 시스템 내에서 발생하는 다양한 알림을 생성하고 발송하는 컨텍스트.

#### Aggregates
- **`Notification`** (ID: `AGG-11`)
  - 책임: 시스템 내에서 발생하는 다양한 알림을 생성하고 발송하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: inferred ⚠️ 추정(검증 필요)
    - `related_stories`:
      - story_03_3: "시터에게 즉시 알림을 발송"
      - story_02_1: "설정된 시간에 알림을 발송한다."
  - **도메인 규칙 (Invariants)**:
    - `` `recipientId is not null` ``
    - `` `message is not empty` ``
    - `` `status in {PENDING, SENT, FAILED, READ}` ``
  - 소속 Domain Entities: (없음)
  - 발행 Domain Events: CareScheduleNotificationSent

#### Domain Entities
(없음)

#### Domain Events
- **`CareScheduleNotificationSent`** (ID: `EVT-04`)
  - 설명: 돌봄 일정 알림이 발송됨.
  - 발행 Aggregate: `Notification`
  - 트리거 Story: `Story-02.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | notificationId | uuid | true |  |  |
    | scheduleId | uuid | true |  |  |
    | recipientId | uuid | true |  |  |
    | message | string | true |  |  |
    | sentAt | datetime | true |  |  |

### 펫 관리 컨텍스트
- **책임 범위**: 펫의 프로필 정보, 건강 기록 등 펫 관련 데이터를 관리하는 컨텍스트.

#### Aggregates
- **`Pet`** (ID: `AGG-08`)
  - 책임: 펫의 기본 정보 및 건강 기록을 관리하는 애그리거트 루트.
  - **PRD 추적성**:
    - `confidence`: direct
    - `related_stories`:
      - story_01_1: "펫의 기본 정보(이름, 종, 생년월일, 성별, 중성화 여부 등)와 건강 기록(성격, 산책 습관, 주의할 점, 병력 메모)을 입력"
  - **도메인 규칙 (Invariants)**:
    - `` `name is not empty` ``
    - `` `species is not empty` ``
    - `` `birthDate is not null` ``
    - `` `name, species, userId combination is unique` ``
  - 소속 Domain Entities: (없음)
  - 발행 Domain Events: PetProfileRegistered, PetProfileUpdated

#### Domain Entities
(없음)

#### Domain Events
- **`PetProfileRegistered`** (ID: `EVT-01`)
  - 설명: 펫 프로필이 새로 등록됨.
  - 발행 Aggregate: `Pet`
  - 트리거 Story: `Story-01.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | petId | uuid | true |  |  |
    | userId | uuid | true |  |  |
    | name | string | true |  |  |
    | species | string | true |  |  |
    | birthDate | date | true |  |  |

- **`PetProfileUpdated`** (ID: `EVT-02`)
  - 설명: 펫 프로필 정보가 수정됨.
  - 발행 Aggregate: `Pet`
  - 트리거 Story: `Story-01.1`
  - **Payload 필드**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | petId | uuid | true |  |  |
    | userId | uuid | true |  |  |
    | updatedFields | object | true |  |  |

3. 구현 체크리스트
- 결제 정산 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트
- 돌봄 예약 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트
- 돌봄 일정 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트
- 돌봄 진행 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트
- 분쟁 관리 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트
- 사용자 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트
- 시터 관리 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트
- 알림 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트
- 펫 관리 컨텍스트
  - [ ] Repository 인터페이스 (Aggregate 별)
  - [ ] Domain Service 클래스
  - [ ] Domain Event 발행 메커니즘 (in-process / Kafka 등 — Architecture 문서 참조)
  - [ ] Event Handler (이벤트 수신 측이 있는 경우)
  - [ ] 도메인 단위 테스트