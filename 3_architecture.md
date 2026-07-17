## 0. 명세 충실도 (Lineage Health)
- Service ↔ Aggregate 매핑: 9 / 9
- Service ↔ Story 매핑: 11 / 11
- Service deployment 명시: 8 / 9
- Connection auth 명시: 41 / 41
- Lineage confidence 분포: direct: 8, inferred: 5, none: 0
- API ↔ Service 매핑: 30 항목.
- 고립된 Service (어떤 connection 의 source/target 도 아님) 존재: 없음

## 1. System Overview
이 시스템은 총 11개의 서비스와 2개의 데이터베이스로 구성된 펫 돌봄 플랫폼입니다. 사용자 인터페이스는 모바일 앱과 웹 프론트엔드로 제공되며, 백엔드 서비스들은 펫 관리, 시터 관리, 돌봄 예약, 결제 정산, 돌봄 진행, 분쟁 관리, 사용자 인증, 돌봄 일정 등 핵심 비즈니스 로직을 처리합니다. 알림 워커는 다양한 알림을 비동기적으로 발송합니다. 모든 백엔드 서비스는 주 관계형 데이터베이스(PostgreSQL)와 캐시 및 실시간 데이터 저장소(Redis)를 활용하여 데이터를 관리하며, 프론트엔드와 백엔드 서비스 간에는 HTTPS/REST 프로토콜을 사용한 인증된 통신이 이루어집니다.

## 2. Service Layer

### 모바일 앱 프론트엔드 (ID: SVC-01, type: Frontend)
- **Tech Stack**: Native (iOS/Android)
- **역할**: 펫 보호자와 시터가 서비스를 이용하는 네이티브 모바일 앱 인터페이스
- **책임 Aggregate (owned_aggregates)**: (Frontend — 서버 Aggregate 를 소유하지 않음. 화면·상태 모델은 SPACK 문서의 Screens 와 이 서비스가 호출하는 API 응답 스키마를 기준으로 구성)
- **PRD 추적성**:
  - `confidence`: inferred
  - `related_stories`:
    - story_08_2: "앱 실행 시 새로 들어온 돌봄 신청"
    - story_01_1: "모바일 환경에서 펫 정보 관리"
    - story_08_1: "앱 실행 시 상단에 시터 검색 기능"
- **배포 (Deployment)**:
  - `Port`: 0 ⚠️ (Frontend 외엔 명세 필요)
  - `Replicas`: 1
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: manual
- **외부 의존성 (External Dependencies)**: (없음)
- **CONNECTS_TO (outgoing)**:
  - 돌봄 일정 서비스 (HTTPS/REST, bearer)
  - 돌봄 예약 서비스 (HTTPS/REST, bearer)
  - 펫 관리 서비스 (HTTPS/REST, bearer)
  - 시터 관리 서비스 (HTTPS/REST, bearer)
  - 사용자 인증 서비스 (HTTPS/REST, bearer)
  - 결제 정산 서비스 (HTTPS/REST, bearer)
  - 분쟁 관리 서비스 (HTTPS/REST, bearer)
  - 돌봄 진행 서비스 (HTTPS/REST, bearer)
- **수신 (incoming)**: (없음)

### 모바일 웹 프론트엔드 (ID: SVC-02, type: Frontend)
- **Tech Stack**: Vue.js
- **역할**: 펫 보호자와 시터가 서비스를 이용하는 모바일 웹 인터페이스
- **책임 Aggregate (owned_aggregates)**: (Frontend — 서버 Aggregate 를 소유하지 않음. 화면·상태 모델은 SPACK 문서의 Screens 와 이 서비스가 호출하는 API 응답 스키마를 기준으로 구성)
- **PRD 추적성**:
  - `confidence`: inferred
  - `related_stories`:
    - story_08_1: "앱 실행 시 상단에 시터 검색 기능"
    - story_01_1: "모바일 환경에서 펫 정보 관리"
    - story_08_2: "앱 실행 시 새로 들어온 돌봄 신청"
- **배포 (Deployment)**:
  - `Port`: 0 ⚠️ (Frontend 외엔 명세 필요)
  - `Replicas`: 1
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: manual
- **외부 의존성 (External Dependencies)**: (없음)
- **CONNECTS_TO (outgoing)**:
  - 결제 정산 서비스 (HTTPS/REST, bearer)
  - 펫 관리 서비스 (HTTPS/REST, bearer)
  - 돌봄 진행 서비스 (HTTPS/REST, bearer)
  - 돌봄 예약 서비스 (HTTPS/REST, bearer)
  - 시터 관리 서비스 (HTTPS/REST, bearer)
  - 돌봄 일정 서비스 (HTTPS/REST, bearer)
  - 사용자 인증 서비스 (HTTPS/REST, bearer)
  - 분쟁 관리 서비스 (HTTPS/REST, bearer)
- **수신 (incoming)**: (없음)

### 결제 정산 서비스 (ID: SVC-03, type: Backend API)
- **Tech Stack**: Spring Boot
- **역할**: 돌봄비 결제, 시터 정산, 환불 및 시터 수입 내역 조회를 처리하는 서비스
- **책임 Aggregate (owned_aggregates)**: Payment
- **PRD 추적성**:
  - `confidence`: direct
  - `related_stories`:
    - story_09_1: "돌봄비를 미리 결제... 돌봄 완료 후 시터에게 정산"
    - story_09_2: "정해진 환불 규정에 따라 돌봄비를 환불"
    - story_09_3: "이번 달 수입과 지급 예정 금액을 확인"
- **배포 (Deployment)**:
  - `Port`: 8080
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-cpu
- **외부 의존성 (External Dependencies)**:
  | 이름 | 종류 | 용도 |
  |------|------|------|
  | Payment Gateway | Payment processor | 결제 및 환불 처리 |
- **CONNECTS_TO (outgoing)**:
  - 알림 워커 (HTTP/REST, api-key)
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
  - 주 데이터베이스 (JDBC/TCP, basic)
- **수신 (incoming)**:
  - 모바일 앱 프론트엔드 (HTTPS/REST, bearer)
  - 모바일 웹 프론트엔드 (HTTPS/REST, bearer)
  - 돌봄 예약 서비스 (HTTPS/REST, bearer)

### 돌봄 예약 서비스 (ID: SVC-04, type: Backend API)
- **Tech Stack**: Spring Boot
- **역할**: 시터 검색, 돌봄 신청, 매칭 확정, 사전 미팅, 정기 돌봄 및 취소 로직을 관리하는 서비스
- **책임 Aggregate (owned_aggregates)**: CareBooking, PreMeeting, RecurringCareBooking
- **PRD 추적성**:
  - `confidence`: direct
  - `related_stories`:
    - story_12_2: "매주 특정 요일에 반복되는 정기 돌봄을 신청"
    - story_12_3: "정기 돌봄 중 특정 회차에 돌봄이 불가능할 경우"
    - story_07_1: "사전 산책 미팅을 예약"
    - story_03_3: "돌봄을 신청하고, 시터가 이를 수락하면 매칭이 확정"
    - story_12_1: "단골 시터에게 바로 재예약을 신청"
- **배포 (Deployment)**:
  - `Port`: 8080
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-cpu
- **외부 의존성 (External Dependencies)**: (없음)
- **CONNECTS_TO (outgoing)**:
  - 주 데이터베이스 (JDBC/TCP, basic)
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
  - 결제 정산 서비스 (HTTPS/REST, bearer)
  - 알림 워커 (HTTP/REST, api-key)
- **수신 (incoming)**:
  - 모바일 앱 프론트엔드 (HTTPS/REST, bearer)
  - 모바일 웹 프론트엔드 (HTTPS/REST, bearer)

### 돌봄 일정 서비스 (ID: SVC-05, type: Backend API)
- **Tech Stack**: Spring Boot
- **역할**: 펫의 건강 관리 및 일상 돌봄을 위한 일정을 등록하고 관리하는 서비스
- **책임 Aggregate (owned_aggregates)**: CareSchedule
- **PRD 추적성**:
  - `confidence`: direct
  - `related_stories`:
    - story_02_1: "예방 접종, 산책, 급여 등의 일정을 등록"
- **배포 (Deployment)**:
  - `Port`: 8080
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-cpu
- **외부 의존성 (External Dependencies)**: (없음)
- **CONNECTS_TO (outgoing)**:
  - 알림 워커 (HTTP/REST, api-key)
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
  - 주 데이터베이스 (JDBC/TCP, basic)
- **수신 (incoming)**:
  - 모바일 앱 프론트엔드 (HTTPS/REST, bearer)
  - 모바일 웹 프론트엔드 (HTTPS/REST, bearer)

### 돌봄 진행 서비스 (ID: SVC-06, type: Backend API)
- **Tech Stack**: Spring Boot
- **역할**: 돌봄일지 작성, 체크인/체크아웃, 산책 경로 기록, 일일 돌봄 요약 카드 생성을 담당하는 서비스
- **책임 Aggregate (owned_aggregates)**: DailyLog, WalkRecord
- **PRD 추적성**:
  - `confidence`: direct
  - `related_stories`:
    - story_04_1: "펫의 사진과 짧은 메모를 포함한 돌봄일지를 작성"
    - story_04_6: "식사, 산책, 배변, 특이사항이 요약된 카드를 자동으로 수신"
    - story_04_3: "앱에서 체크인/체크아웃 기능을 사용하여 시간을 기록"
    - story_04_5: "산책 시작 시 경로 기록을 활성화하고 종료 시 비활성화"
- **배포 (Deployment)**:
  - `Port`: 8080
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-cpu
- **외부 의존성 (External Dependencies)**: (없음)
- **CONNECTS_TO (outgoing)**:
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
  - 주 데이터베이스 (JDBC/TCP, basic)
  - 알림 워커 (HTTP/REST, api-key)
- **수신 (incoming)**:
  - 모바일 앱 프론트엔드 (HTTPS/REST, bearer)
  - 모바일 웹 프론트엔드 (HTTPS/REST, bearer)

### 분쟁 관리 서비스 (ID: SVC-07, type: Backend API)
- **Tech Stack**: Spring Boot
- **역할**: 돌봄 과정에서 발생한 문제에 대한 분쟁 접수 및 운영팀 중재를 지원하는 서비스
- **책임 Aggregate (owned_aggregates)**: Dispute
- **PRD 추적성**:
  - `confidence`: direct
  - `related_stories`:
    - story_11_1: "해당 돌봄 건에서 직접 분쟁을 접수"
- **배포 (Deployment)**:
  - `Port`: 8080
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-cpu
- **외부 의존성 (External Dependencies)**: (없음)
- **CONNECTS_TO (outgoing)**:
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
  - 알림 워커 (HTTP/REST, api-key)
  - 주 데이터베이스 (JDBC/TCP, basic)
- **수신 (incoming)**:
  - 모바일 앱 프론트엔드 (HTTPS/REST, bearer)
  - 모바일 웹 프론트엔드 (HTTPS/REST, bearer)

### 사용자 인증 서비스 (ID: SVC-08, type: Backend API)
- **Tech Stack**: Spring Boot
- **역할**: 소셜 로그인, 회원가입 시 역할 선택 등 사용자 인증 및 계정 관리를 담당하는 서비스
- **책임 Aggregate (owned_aggregates)**: User
- **PRD 추적성**:
  - `confidence`: direct
  - `related_stories`:
    - story_06_2: "보호자 또는 시터 역할을 선택"
    - story_06_1: "카카오 또는 구글 계정을 통해 간편하게 인증"
- **배포 (Deployment)**:
  - `Port`: 8080
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-cpu
- **외부 의존성 (External Dependencies)**:
  | 이름 | 종류 | 용도 |
  |------|------|------|
  | Google OAuth | OAuth provider | 구글 계정 인증 |
  | Kakao OAuth | OAuth provider | 카카오 계정 인증 |
- **CONNECTS_TO (outgoing)**:
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
  - 주 데이터베이스 (JDBC/TCP, basic)
- **수신 (incoming)**:
  - 모바일 앱 프론트엔드 (HTTPS/REST, bearer)
  - 모바일 웹 프론트엔드 (HTTPS/REST, bearer)

### 시터 관리 서비스 (ID: SVC-09, type: Backend API)
- **Tech Stack**: Spring Boot
- **역할**: 펫시터 등록 및 심사, 시터 프로필 관리, 시터 검색, 후기 관리를 담당하는 서비스
- **책임 Aggregate (owned_aggregates)**: Review, Sitter
- **PRD 추적성**:
  - `confidence`: direct
  - `related_stories`:
    - story_04_2: "시터에 대한 후기를 작성"
    - story_03_1: "지역, 날짜, 동물 종류를 기준으로 시터를 검색"
    - story_03_2: "시터의 사진, 경력, 돌봄 스타일... 확인"
    - story_05_1: "필요한 정보를 등록하고 심사를 거쳐"
- **배포 (Deployment)**:
  - `Port`: 8080
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-cpu
- **외부 의존성 (External Dependencies)**: (없음)
- **CONNECTS_TO (outgoing)**:
  - 주 데이터베이스 (JDBC/TCP, basic)
  - 알림 워커 (HTTP/REST, api-key)
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
- **수신 (incoming)**:
  - 모바일 앱 프론트엔드 (HTTPS/REST, bearer)
  - 모바일 웹 프론트엔드 (HTTPS/REST, bearer)

### 펫 관리 서비스 (ID: SVC-10, type: Backend API)
- **Tech Stack**: Spring Boot
- **역할**: 펫 프로필 등록 및 수정 등 펫 정보를 체계적으로 관리하는 서비스
- **책임 Aggregate (owned_aggregates)**: Pet
- **PRD 추적성**:
  - `confidence`: direct
  - `related_stories`:
    - story_01_1: "펫의 기본 정보... 건강 기록... 입력"
- **배포 (Deployment)**:
  - `Port`: 8080
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-cpu
- **외부 의존성 (External Dependencies)**: (없음)
- **CONNECTS_TO (outgoing)**:
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
  - 주 데이터베이스 (JDBC/TCP, basic)
- **수신 (incoming)**:
  - 모바일 앱 프론트엔드 (HTTPS/REST, bearer)
  - 모바일 웹 프론트엔드 (HTTPS/REST, bearer)

### 알림 워커 (ID: SVC-11, type: Background Worker)
- **Tech Stack**: Spring Boot
- **역할**: 푸시 알림, 이메일 알림 등 다양한 알림을 비동기적으로 발송하는 백그라운드 워커
- **책임 Aggregate (owned_aggregates)**: Notification
- **PRD 추적성**:
  - `confidence`: inferred
  - `related_stories`:
    - story_02_1: "설정된 시간에 푸시 알림을 발송"
    - story_04_6: "저녁 8시에 보호자에게 자동 발송"
    - story_03_3: "시터에게 즉시 알림을 발송"
    - story_04_1: "보호자에게 실시간으로 알림을 발송"
- **배포 (Deployment)**:
  - `Port`: 0 ⚠️ (Frontend 외엔 명세 필요)
  - `Replicas`: 2
  - `Health check`: (없음)
  - `Required env vars`: (없음)
  - `Scaling`: auto-memory
- **외부 의존성 (External Dependencies)**:
  | 이름 | 종류 | 용도 |
  |------|------|------|
  | Email Service | Email | 이메일 알림 발송 |
  | FCM | Push Notification | 모바일 푸시 알림 발송 |
- **CONNECTS_TO (outgoing)**:
  - 캐시 및 실시간 데이터 저장소 (RESP/TCP, basic)
  - 주 데이터베이스 (JDBC/TCP, basic)
- **수신 (incoming)**:
  - 결제 정산 서비스 (HTTP/REST, api-key)
  - 돌봄 예약 서비스 (HTTP/REST, api-key)
  - 돌봄 일정 서비스 (HTTP/REST, api-key)
  - 돌봄 진행 서비스 (HTTP/REST, api-key)
  - 분쟁 관리 서비스 (HTTP/REST, api-key)
  - 시터 관리 서비스 (HTTP/REST, api-key)

## 3. Data Layer

### 주 데이터베이스 (ID: DB-01, type: Relational Database)
- **Tech Stack**: PostgreSQL
- **역할**: 사용자, 펫, 시터, 돌봄 예약, 일정, 결제, 분쟁 등 모든 핵심 비즈니스 데이터를 저장하는 주 관계형 데이터베이스. 데이터 무결성과 트랜잭션 처리가 중요합니다.
- **PRD 추적성**:
  - `confidence`: inferred
  - `related_stories`:
    - story_02_1: "CareSchedule 엔티티 생성"
    - story_01_1: "펫 엔티티 생성/업데이트"
    - story_09_1: "결제 금액을 안전하게 보관"
- **접근 서비스 (incoming)**:
  - 결제 정산 서비스 (JDBC/TCP)
  - 돌봄 예약 서비스 (JDBC/TCP)
  - 돌봄 일정 서비스 (JDBC/TCP)
  - 돌봄 진행 서비스 (JDBC/TCP)
  - 분쟁 관리 서비스 (JDBC/TCP)
  - 사용자 인증 서비스 (JDBC/TCP)
  - 시터 관리 서비스 (JDBC/TCP)
  - 펫 관리 서비스 (JDBC/TCP)
  - 알림 워커 (JDBC/TCP)

### 캐시 및 실시간 데이터 저장소 (ID: DB-02, type: Key-Value Store)
- **Tech Stack**: Redis
- **역할**: 사용자 세션, 캐싱, 실시간 알림 큐, 산책 경로의 임시 저장 등 빠른 읽기/쓰기가 필요한 데이터를 처리합니다.
- **PRD 추적성**:
  - `confidence`: inferred
  - `related_stories`:
    - story_04_5: "GPS를 통해 산책 경로 기록을 시작"
    - story_04_1: "네트워크 신호가 없는 환경에서 찍은 사진은 나중에 신호가 잡히면 자동으로 업로드"
- **접근 서비스 (incoming)**:
  - 결제 정산 서비스 (RESP/TCP)
  - 돌봄 예약 서비스 (RESP/TCP)
  - 돌봄 일정 서비스 (RESP/TCP)
  - 돌봄 진행 서비스 (RESP/TCP)
  - 분쟁 관리 서비스 (RESP/TCP)
  - 사용자 인증 서비스 (RESP/TCP)
  - 시터 관리 서비스 (RESP/TCP)
  - 펫 관리 서비스 (RESP/TCP)
  - 알림 워커 (RESP/TCP)

## 4. Connection Map
| From | To | Protocol | Auth | 설명 |
|---|---|---|---|---|
| 모바일 앱 프론트엔드 | 돌봄 일정 서비스 | HTTPS/REST | bearer | 돌봄 일정 관리 API 호출 |
| 모바일 앱 프론트엔드 | 돌봄 예약 서비스 | HTTPS/REST | bearer | 돌봄 예약 및 매칭 API 호출 |
| 모바일 앱 프론트엔드 | 펫 관리 서비스 | HTTPS/REST | bearer | 펫 프로필 관리 API 호출 |
| 모바일 앱 프론트엔드 | 시터 관리 서비스 | HTTPS/REST | bearer | 시터 검색 및 프로필 API 호출 |
| 모바일 앱 프론트엔드 | 사용자 인증 서비스 | HTTPS/REST | bearer | 사용자 인증 및 역할 선택 API 호출 |
| 모바일 앱 프론트엔드 | 결제 정산 서비스 | HTTPS/REST | bearer | 돌봄비 결제 및 정산 API 호출 |
| 모바일 앱 프론트엔드 | 분쟁 관리 서비스 | HTTPS/REST | bearer | 분쟁 접수 API 호출 |
| 모바일 앱 프론트엔드 | 돌봄 진행 서비스 | HTTPS/REST | bearer | 돌봄 진행 상황 및 일지 API 호출 |
| 모바일 웹 프론트엔드 | 결제 정산 서비스 | HTTPS/REST | bearer | 돌봄비 결제 및 정산 API 호출 |
| 모바일 웹 프론트엔드 | 펫 관리 서비스 | HTTPS/REST | bearer | 펫 프로필 관리 API 호출 |
| 모바일 웹 프론트엔드 | 돌봄 진행 서비스 | HTTPS/REST | bearer | 돌봄 진행 상황 및 일지 API 호출 |
| 모바일 웹 프론트엔드 | 돌봄 예약 서비스 | HTTPS/REST | bearer | 돌봄 예약 및 매칭 API 호출 |
| 모바일 웹 프론트엔드 | 시터 관리 서비스 | HTTPS/REST | bearer | 시터 검색 및 프로필 API 호출 |
| 모바일 웹 프론트엔드 | 돌봄 일정 서비스 | HTTPS/REST | bearer | 돌봄 일정 관리 API 호출 |
| 모바일 웹 프론트엔드 | 사용자 인증 서비스 | HTTPS/REST | bearer | 사용자 인증 및 역할 선택 API 호출 |
| 모바일 웹 프론트엔드 | 분쟁 관리 서비스 | HTTPS/REST | bearer | 분쟁 접수 API 호출 |
| 결제 정산 서비스 | 알림 워커 | HTTP/REST | api-key | 결제/정산 완료 알림 요청 |
| 결제 정산 서비스 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 결제 관련 캐싱 및 임시 데이터 Read/Write |
| 결제 정산 서비스 | 주 데이터베이스 | JDBC/TCP | basic | 결제 및 정산 원장 데이터 Read/Write |
| 돌봄 예약 서비스 | 주 데이터베이스 | JDBC/TCP | basic | 돌봄 예약 및 매칭 데이터 Read/Write |
| 돌봄 예약 서비스 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 돌봄 예약 관련 캐싱 및 임시 데이터 Read/Write |
| 돌봄 예약 서비스 | 결제 정산 서비스 | HTTPS/REST | bearer | 돌봄 신청 시 결제 요청 |
| 돌봄 예약 서비스 | 알림 워커 | HTTP/REST | api-key | 돌봄 신청/매칭/취소/사전미팅 알림 요청 |
| 돌봄 일정 서비스 | 알림 워커 | HTTP/REST | api-key | 돌봄 일정 알림 요청 |
| 돌봄 일정 서비스 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 돌봄 일정 알림 스케줄링 데이터 Read/Write |
| 돌봄 일정 서비스 | 주 데이터베이스 | JDBC/TCP | basic | 돌봄 일정 데이터 Read/Write |
| 돌봄 진행 서비스 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 산책 경로 실시간 데이터 및 돌봄일지 임시 저장 |
| 돌봄 진행 서비스 | 주 데이터베이스 | JDBC/TCP | basic | 돌봄일지, 체크인/아웃, 산책 경로 데이터 Read/Write |
| 돌봄 진행 서비스 | 알림 워커 | HTTP/REST | api-key | 돌봄일지/요약 카드 알림 요청 |
| 분쟁 관리 서비스 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 분쟁 관련 캐싱 및 임시 데이터 Read/Write |
| 분쟁 관리 서비스 | 알림 워커 | HTTP/REST | api-key | 분쟁 접수/상태 변경 알림 요청 |
| 분쟁 관리 서비스 | 주 데이터베이스 | JDBC/TCP | basic | 분쟁 기록 데이터 Read/Write |
| 사용자 인증 서비스 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 사용자 세션 및 토큰 관리 |
| 사용자 인증 서비스 | 주 데이터베이스 | JDBC/TCP | basic | 사용자 계정 및 역할 데이터 Read/Write |
| 시터 관리 서비스 | 주 데이터베이스 | JDBC/TCP | basic | 시터 프로필, 심사, 후기 데이터 Read/Write |
| 시터 관리 서비스 | 알림 워커 | HTTP/REST | api-key | 시터 심사 결과 알림 요청 |
| 시터 관리 서비스 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 시터 검색 결과 캐싱 |
| 펫 관리 서비스 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 펫 프로필 관련 캐싱 |
| 펫 관리 서비스 | 주 데이터베이스 | JDBC/TCP | basic | 펫 프로필 데이터 Read/Write |
| 알림 워커 | 캐시 및 실시간 데이터 저장소 | RESP/TCP | basic | 알림 발송 큐 및 상태 관리 |
| 알림 워커 | 주 데이터베이스 | JDBC/TCP | basic | 알림 내용 및 사용자 설정 조회 |

## 5. API ↔ Service Mapping
| API | Service | 배치 사유 |
|---|---|---|
| PATCH /api/v1/carebookings/{bookingId}/accept — 돌봄 매칭 확정 (시터 수락) | 결제 정산 서비스 | Payment 도메인 비즈니스 로직 담당 |
| PATCH /api/v1/pets/{petId} — 펫 프로필 수정 | 결제 정산 서비스 | Payment/Settlement 도메인 비즈니스 로직 담당 |
| PATCH /api/v1/carebookings/{bookingId}/dailysummary/sendtime — 일일 돌봄 요약 카드 발송 시간 변경 | 결제 정산 서비스 | Payment 도메인 비즈니스 로직 담당 |
| POST /api/v1/sitters/registrations — 시터 등록 신청 | 돌봄 예약 서비스 | PreMeeting 도메인 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/walks/end — 산책 경로 기록 종료 | 돌봄 예약 서비스 | PreMeeting 도메인 비즈니스 로직 담당 |
| PUT /api/v1/users/{userId}/role — 사용자 역할 선택 | 돌봄 예약 서비스 | RecurringCareBooking 도메인 비즈니스 로직 담당 |
| PATCH /api/v1/premeetings/{meetingId}/status — 사전 미팅 상태 변경 (시터 수락/거절) | 돌봄 예약 서비스 | CareBooking 도메인 비즈니스 로직 담당 |
| GET /api/v1/carebookings/{bookingId}/timeline — 돌봄 상세 타임라인 조회 | 돌봄 예약 서비스 | CareBooking 도메인 비즈니스 로직 담당 |
| POST /api/v1/auth/social/kakao/login — 소셜 로그인 (Kakao) | 돌봄 예약 서비스 | 시터 대시보드 돌봄 신청/일정 관련 비즈니스 로직 담당 |
| POST /api/v1/payments/{paymentId}/settle — 돌봄비 정산 | 돌봄 예약 서비스 | RecurringCareBooking 도메인 비즈니스 로직 담당 |
| GET /api/v1/users/{userId}/favorite-sitters — 단골 시터 목록 조회 | 돌봄 예약 서비스 | CareBooking 도메인 비즈니스 로직 담당 |
| GET /api/v1/sitters/{sitterId}/earnings — 시터 수입 및 정산 내역 조회 | 돌봄 일정 서비스 | CareSchedule 도메인 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/reviews — 돌봄 후기 작성 | 돌봄 진행 서비스 | WalkRecord 도메인 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/disputes — 분쟁 접수 | 돌봄 진행 서비스 | DailySummary 도메인 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/checkin — 돌봄 체크인 | 돌봄 진행 서비스 | WalkRecord 도메인 비즈니스 로직 담당 |
| POST /api/v1/careschedules — 돌봄 일정 등록 | 돌봄 진행 서비스 | 돌봄 체크인/체크아웃 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/checkout — 돌봄 체크아웃 | 돌봄 진행 서비스 | DailySummary 도메인 비즈니스 로직 담당 |
| POST /api/v1/pets — 펫 프로필 등록 | 돌봄 진행 서비스 | 돌봄 체크인/체크아웃 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/dailylogs — 돌봄일지 작성 | 돌봄 진행 서비스 | WalkRecord 도메인 비즈니스 로직 담당 |
| GET /api/v1/carebookings/{bookingId}/walks — 산책 경로 조회 | 돌봄 진행 서비스 | DailyLog 도메인 비즈니스 로직 담당 |
| POST /api/v1/carebookings — 돌봄 신청 | 돌봄 진행 서비스 | 돌봄 상세 타임라인 조회 비즈니스 로직 담당 |
| PATCH /api/v1/recurring-carebookings/{recurringBookingId}/sessions/{sessionId}/skip — 정기 돌봄 회차 건너뛰기 | 분쟁 관리 서비스 | Dispute 도메인 비즈니스 로직 담당 |
| PATCH /api/v1/disputes/{disputeId}/status — 분쟁 상태 변경 (운영팀) | 분쟁 관리 서비스 | Dispute 도메인 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/walks/start — 산책 경로 기록 시작 | 사용자 인증 서비스 | User 도메인 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/premeetings — 사전 미팅 예약 | 사용자 인증 서비스 | User 인증 도메인 비즈니스 로직 담당 |
| POST /api/v1/recurring-carebookings — 정기 돌봄 서비스 신청 | 사용자 인증 서비스 | User 인증 도메인 비즈니스 로직 담당 |
| POST /api/v1/carebookings/{bookingId}/cancel — 돌봄 취소 | 시터 관리 서비스 | Sitter 도메인 비즈니스 로직 담당 |
| POST /api/v1/auth/social/google/login — 소셜 로그인 (Google) | 시터 관리 서비스 | 보호자 대시보드 시터 검색/추천 관련 비즈니스 로직 담당 |
| PATCH /api/v1/sitters/{sitterId}/status — 시터 심사 상태 변경 (운영팀) | 시터 관리 서비스 | Sitter 도메인 비즈니스 로직 담당 |
| GET /api/v1/carebookings/{bookingId}/dailysummary — 일일 돌봄 요약 카드 조회 | 시터 관리 서비스 | Review 도메인 비즈니스 로직 담당 |
| GET /api/v1/sitters/{sitterId} — 시터 프로필 조회 | 시터 관리 서비스 | Sitter 도메인 비즈니스 로직 담당 |
| GET /api/v1/sitters — 시터 검색 | 시터 관리 서비스 | Sitter 도메인 비즈니스 로직 담당 |
| POST /api/v1/payments — 돌봄비 결제 | 시터 관리 서비스 | Sitter 도메인 비즈니스 로직 담당 |
| GET /api/v1/users/{userId}/dashboard/owner — 보호자 대시보드 조회 | 펫 관리 서비스 | Pet 도메인 비즈니스 로직 담당 |
| GET /api/v1/users/{userId}/dashboard/sitter — 시터 대시보드 조회 | 펫 관리 서비스 | Pet 도메인 비즈니스 로직 담당 |

## 6. 구현 체크리스트

### 모바일 앱 프론트엔드
- [ ] 프로젝트 셋업 (Native (iOS/Android) 환경 구성)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 모바일 웹 프론트엔드
- [ ] 프로젝트 셋업 (Vue.js 환경 구성)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 결제 정산 서비스
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 돌봄 예약 서비스
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 돌봄 일정 서비스
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 돌봄 진행 서비스
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 분쟁 관리 서비스
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 사용자 인증 서비스
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 시터 관리 서비스
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 펫 관리 서비스
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 알림 워커
- [ ] 프로젝트 셋업 (Spring Boot 환경 구성)
- [ ] 책임 Aggregate 의 도메인 모델 통합 (DDD 문서 참조)
- [ ] 외부 통신 클라이언트 구현 (CONNECTS_TO 기준)
- [ ] 데이터 영속화 (Database 연결)
- [ ] 헬스체크 / 로깅 / 메트릭
- [ ] 컨테이너화 + CI/CD

### 주 데이터베이스
- [ ] 인스턴스 프로비저닝
- [ ] 스키마 마이그레이션
- [ ] 백업/복구 전략

### 캐시 및 실시간 데이터 저장소
- [ ] 인스턴스 프로비저닝
- [ ] 스키마 마이그레이션
- [ ] 백업/복구 전략