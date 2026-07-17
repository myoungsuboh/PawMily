# 소프트웨어 아키텍처 명세서

본 문서는 AI 코딩 에이전트(Claude Code / Cursor 등)에게 전달되어 코드 생성 입력으로 활용됩니다. 에이전트가 추측 없이 코드를 만들 수 있도록 상세한 명세를 제공합니다.

---

## 0. 명세 충실도 (Lineage Health)

-   **API ↔ Story 매핑**: 35/35 (100%)
-   **API ↔ Service 매핑**: 35/35 (100%)
-   **API request_body 명시**: 20/20 (100%) (POST/PUT/PATCH API 중 `fields`가 비어있지 않은 비율)
-   **API response_body 명시**: 35/35 (100%) (전체 API 중 `response_body.fields`가 비어있지 않은 비율)
-   **API error_cases 명시**: 35/35 (100%) (전체 API 중 `error_cases`가 비어있지 않은 비율)
-   **API auth 명세**: 31/35 (88%) (`auth.required=true` 비율)
-   **Entity attribute 명시**: 20/20 (100%) (`attributes`가 비어있지 않은 Entity 수 / 전체 Entity 수)
-   **Attribute 타입 명시율**: 120/120 (100%) (전체 attribute 중 `type != "unknown"` 비율)
-   **Entity lineage confidence 분포**: `direct: 15, inferred: 5, none: 0`

---

## 1. APIs

### POST /api/v1/pets
-   **설명**: 새로운 펫의 기본 정보와 건강 기록을 등록합니다.
-   **구현 서비스**: 펫 관리 서비스
-   **구현 Story**: Story-01.1
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | ownerId | uuid | O | | 펫 보호자 고유 식별자 |
    | name | string | O | len<=20 | 펫 이름 |
    | species | string | O | | 펫 종 |
    | birthDate | date | O | YYYY-MM-DD | 펫 생년월일 |
    | gender | enum | - | enum: MALE|FEMALE|UNKNOWN | 펫 성별 |
    | neutered | boolean | - | | 중성화 여부 |
    | personality | string | - | len<=255 | 펫 성격 |
    | walkHabits | string | - | len<=255 | 산책 습관 |
    | notes | string | - | len<=500 | 주의할 점 |
    | medicalHistory | string | - | len<=500 | 병력 메모 |
    ```json
    {"ownerId": "uuid-owner", "name": "멍멍이", "species": "강아지", "birthDate": "2022-01-01", "gender": "MALE", "neutered": true, "personality": "활발함", "walkHabits": "하루 2회", "notes": "간식 좋아함", "medicalHistory": "없음"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | petId | uuid | O | | 생성된 펫 고유 식별자 |
    | name | string | O | | 펫 이름 |
    | species | string | O | | 펫 종 |
    ```json
    {"petId": "uuid-123", "name": "멍멍이", "species": "강아지"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 필수 정보 누락 또는 유효하지 않은 형식 | 잘못된 입력값입니다 | 필수 정보가 누락되거나 유효하지 않은 형식으로 입력되면, 시스템은 해당 필드에 대한 구체적인 오류 메시지를 표시하고, 저장 요청을 거부해야 한다. |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 409 | DUPLICATE_PET | 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있음 | 이미 등록된 펫입니다 | 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우 |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**: (없음)
    -   **설명**: 로그인한 보호자만 펫을 등록할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-07: 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우 중복 등록을 방지해야 한다.
    -   POL-09: 펫 프로필 등록 및 수정 시 모든 필수 정보(이름, 종, 생년월일)가 유효하게 입력되지 않으면 저장 요청을 거부해야 한다.
    -   POL-18: 펫 프로필 화면에 업데이트된 정보를 1초 이내에 표시해야 한다.
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### PATCH /api/v1/pets/{petId}
-   **설명**: 기존 펫의 정보를 업데이트합니다.
-   **구현 서비스**: 결제 정산 서비스
-   **구현 Story**: Story-01.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | petId | uuid | O | | 펫 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | name | string | - | len<=20 | 펫 이름 |
    | species | string | - | | 펫 종 |
    | birthDate | date | - | YYYY-MM-DD | 펫 생년월일 |
    | gender | enum | - | enum: MALE|FEMALE|UNKNOWN | 펫 성별 |
    | neutered | boolean | - | | 중성화 여부 |
    | personality | string | - | len<=255 | 펫 성격 |
    | walkHabits | string | - | len<=255 | 산책 습관 |
    | notes | string | - | len<=500 | 주의할 점 |
    | medicalHistory | string | - | len<=500 | 병력 메모 |
    ```json
    {"name": "멍멍이2", "personality": "차분함"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | petId | uuid | O | | 업데이트된 펫 고유 식별자 |
    | name | string | O | | 펫 이름 |
    ```json
    {"petId": "uuid-123", "name": "멍멍이2", "personality": "차분함"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 유효하지 않은 형식으로 입력 | 잘못된 입력값입니다 | 필수 정보가 누락되거나 유효하지 않은 형식으로 입력되면, 시스템은 해당 필드에 대한 구체적인 오류 메시지를 표시하고, 저장 요청을 거부해야 한다. |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_OWNER | 본인 소유 펫 정보 아님 | 권한이 없습니다 | |
    | 404 | PET_NOT_FOUND | petId에 해당하는 펫을 찾을 수 없음 | 펫을 찾을 수 없습니다 | |
    | 409 | DUPLICATE_PET | 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있음 | 이미 등록된 펫입니다 | 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우 |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**:
        ```
        Pet.ownerId == requester.userId
        ```
    -   **설명**: 로그인한 보호자 본인 소유의 펫 정보만 수정 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-07: 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우 중복 등록을 방지해야 한다.
    -   POL-09: 펫 프로필 등록 및 수정 시 모든 필수 정보(이름, 종, 생년월일)가 유효하게 입력되지 않으면 저장 요청을 거부해야 한다.
    -   POL-18: 펫 프로필 화면에 업데이트된 정보를 1초 이내에 표시해야 한다.
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### POST /api/v1/careschedules
-   **설명**: 펫의 건강 관리 및 일상 돌봄을 위한 일정을 등록합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-02.1
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | petId | uuid | O | | 펫 고유 식별자 |
    | userId | uuid | O | | 사용자 고유 식별자 |
    | type | enum | O | enum: VACCINATION|WALK|FEEDING|GROOMING|MEDICATION|ETC | 일정 종류 |
    | date | date | O | YYYY-MM-DD, future_date | 일정 날짜 |
    | time | string | - | HH:MM | 일정 시간 |
    | notificationEnabled | boolean | - | | 알림 설정 활성화 여부 |
    | isRecurring | boolean | - | | 반복 일정 여부 |
    | repeatEndDate | date | - | YYYY-MM-DD, after_date:date | 반복 일정 종료일 (반복 일정 시 필수) |
    ```json
    {"petId": "uuid-pet", "userId": "uuid-user", "type": "VACCINATION", "date": "2024-08-01", "time": "10:00", "notificationEnabled": true, "isRecurring": false}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | scheduleId | uuid | O | | 생성된 돌봄 일정 고유 식별자 |
    | type | string | O | | 일정 종류 |
    | date | date | O | | 일정 날짜 |
    ```json
    {"scheduleId": "uuid-123", "type": "VACCINATION", "date": "2024-08-01"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 과거 날짜로 일정을 등록하려 하거나, 필수 정보 누락 | 잘못된 입력값입니다 | 과거 날짜로 일정을 등록하려 하거나, 필수 정보(일정 종류, 날짜)가 누락되면 |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**: (없음)
    -   **설명**: 로그인한 보호자만 돌봄 일정을 등록할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-06: 과거 날짜로 일정을 등록하려 하거나, 필수 정보(일정 종류, 날짜)가 누락되면 저장 요청을 거부해야 한다.
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### GET /api/v1/sitters
-   **설명**: 지역, 날짜, 동물 종류를 기준으로 펫시터를 검색하고, 추가 필터 및 정렬 옵션을 적용합니다.
-   **구현 서비스**: 시터 관리 서비스
-   **구현 Story**: Story-03.1
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | region | string | O | len<=50 | 검색할 지역 |
    | date | date | O | YYYY-MM-DD | 돌봄 희망 날짜 |
    | petType | enum | O | enum: DOG|CAT|ETC | 돌봄 받을 동물 종류 |
    | careType | enum | - | enum: BOARDING|VISITING | 돌봄 유형 (위탁/방문) |
    | sortBy | enum | - | enum: REVIEW_COUNT|DISTANCE | 정렬 기준 (후기 많은 순, 가까운 순) |
    | filter | array | - | item: string | 추가 필터 (예: '고양이 가능', '대형견 가능') |
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitters | array | O | item: SitterSummary | 검색 조건에 맞는 시터 목록 |
    ```json
    [{"sitterId": "uuid-123", "name": "김시터", "rating": 4.9, "careTypesOffered": ["고양이 방문 돌봄 전문가"]}]
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 필수 검색 조건 누락 또는 유효하지 않은 형식 | 잘못된 검색 조건입니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
-   **인증/권한 (Authorization)**:
    -   🌐 익명 허용
    -   **필요 역할**: `[]`
    -   **소유권 검사**: (없음)
    -   **설명**: 로그인 없이도 시터 검색이 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-17: 시터 검색 시 조건에 맞는 시터 목록을 2초 이내에 표시해야 한다.

### GET /api/v1/sitters/{sitterId}
-   **설명**: 특정 펫시터의 상세 프로필 (사진, 경력, 돌봄 스타일, 가능한 동물/날짜, 후기)을 조회합니다.
-   **구현 서비스**: 시터 관리 서비스
-   **구현 Story**: Story-03.2
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | O | | 시터 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | O | | 시터 고유 식별자 |
    | name | string | O | | 시터 이름 |
    | profileImageUrl | string | - | url | 시터 프로필 사진 URL |
    | experience | string | - | | 시터 경력 |
    | careStyle | string | - | | 돌봄 스타일 소개 |
    | availablePetTypes | array | O | item: string | 돌봄 가능한 동물 종류 |
    | availableDates | array | O | item: date | 돌봄 가능한 날짜 |
    | reviews | array | O | item: ReviewSummary | 시터에게 받은 후기 목록 |
    | careTypesOffered | array | - | item: string | 이수한 돌봄 유형 뱃지 |
    ```json
    {"sitterId": "uuid-123", "name": "김시터", "profileImageUrl": "http://example.com/sitter.jpg", "experience": "5년", "careStyle": "친화적", "availablePetTypes": ["강아지", "고양이"], "availableDates": ["2024-07-20"], "reviews": [{"reviewId": "uuid-456", "rating": 5, "comment": "최고예요"}], "careTypesOffered": ["고양이 방문 돌봄 전문가"]}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 404 | SITTER_NOT_FOUND | sitterId에 해당하는 시터를 찾을 수 없음 | 시터를 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🌐 익명 허용
    -   **필요 역할**: `[]`
    -   **소유권 검사**: (없음)
    -   **설명**: 로그인 없이도 시터 프로필 조회가 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### POST /api/v1/carebookings
-   **설명**: 펫 보호자가 원하는 시터에게 돌봄을 신청합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-03.3
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | ownerId | uuid | O | | 펫 보호자 고유 식별자 |
    | sitterId | uuid | O | | 펫시터 고유 식별자 |
    | petId | uuid | O | | 돌봄 받을 펫 고유 식별자 |
    | careType | enum | O | enum: BOARDING|VISITING | 돌봄 유형 (위탁/방문) |
    | startDate | date | O | YYYY-MM-DD | 돌봄 시작 날짜 |
    | endDate | date | O | YYYY-MM-DD | 돌봄 종료 날짜 |
    | startTime | string | - | HH:MM | 방문 돌봄 시작 시간 (방문 돌봄 시 필수) |
    | endTime | string | - | HH:MM | 방문 돌봄 종료 시간 (방문 돌봄 시 필수) |
    | requests | string | - | len<=500 | 보호자의 요청사항 |
    ```json
    {"ownerId": "uuid-owner", "sitterId": "uuid-sitter", "petId": "uuid-pet", "careType": "VISITING", "startDate": "2024-07-20", "endDate": "2024-07-20", "startTime": "09:00", "endTime": "18:00", "requests": "간식 많이 주세요"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 생성된 돌봄 예약 고유 식별자 |
    | status | enum | O | enum: PENDING|ACCEPTED|REJECTED|COMPLETED|CANCELLED|DISPUTED | 돌봄 예약 상태 |
    ```json
    {"bookingId": "uuid-123", "status": "PENDING"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 필수 정보 누락, 유효하지 않은 날짜/시간, 시터의 돌봄 불가 | 잘못된 입력값입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 404 | SITTER_NOT_FOUND | sitterId에 해당하는 시터를 찾을 수 없음 | 시터를 찾을 수 없습니다 | |
    | 409 | SITTER_UNAVAILABLE | 선택한 날짜/시간에 시터가 돌봄 불가능 | 시터가 해당 시간에 돌봄이 불가능합니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**: (없음)
    -   **설명**: 로그인한 보호자만 돌봄을 신청할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-11: 돌봄 신청 시 결제가 완료되지 않으면 예약이 확정되지 않도록 해야 한다.
    -   POL-14: 시터가 하루(24시간) 이내에 돌봄 신청에 응답이 없을 경우 보호자에게 '다른 시터도 찾아보세요' 알림을 발송해야 한다.
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### PATCH /api/v1/carebookings/{bookingId}/accept
-   **설명**: 펫시터가 돌봄 신청을 수락하여 매칭을 확정합니다.
-   **구현 서비스**: 돌봄 예약 서비스
-   **구현 Story**: Story-03.3
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: ⚠️ Request body 미명시 — 에이전트가 임의 schema 정의 위험. PRD/변환 단계 디테일 보강 필요.
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
    | status | enum | O | enum: PENDING|ACCEPTED|REJECTED|COMPLETED|CANCELLED|DISPUTED | 돌봄 예약 상태 |
    ```json
    {"bookingId": "uuid-booking", "status": "ACCEPTED"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_STATUS | 돌봄 예약 상태가 PENDING이 아님 | 이미 처리된 돌봄 신청입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 시터가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 시터만 수락할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-11: 돌봄 신청 시 결제가 완료되지 않으면 예약이 확정되지 않도록 해야 한다.
    -   POL-14: 시터가 하루(24시간) 이내에 돌봄 신청에 응답이 없을 경우 보호자에게 '다른 시터도 찾아보세요' 알림을 발송해야 한다.

### POST /api/v1/carebookings/{bookingId}/dailylogs
-   **설명**: 펫시터가 돌봄 진행 중에 펫의 사진과 짧은 메모를 포함한 돌봄일지를 작성하여 보호자에게 전송합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-04.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | memo | string | O | len<=500 | 돌봄일지 메모 |
    | imageUrl | string | - | url | 펫 사진 URL |
    ```json
    {"memo": "오늘 멍멍이와 즐거운 산책을 했어요!", "imageUrl": "http://example.com/pet_photo.jpg"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | logId | uuid | O | | 생성된 돌봄일지 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | logTime | datetime | O | | 돌봄일지 작성 시각 (UTC) |
    ```json
    {"logId": "uuid-123", "bookingId": "uuid-booking", "logTime": "2024-07-20T12:00:00Z"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 필수 정보 누락 또는 유효하지 않은 형식 | 잘못된 입력값입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 시터가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 시터만 돌봄일지를 작성할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### POST /api/v1/carebookings/{bookingId}/reviews
-   **설명**: 돌봄 서비스 완료 후 펫 보호자가 시터에 대한 후기를 작성합니다.
-   **구현 서비스**: 시터 관리 서비스
-   **구현 Story**: Story-04.2
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | rating | integer | O | 1~5 | 평점 (1~5점) |
    | comment | string | - | len<=1000 | 후기 내용 |
    ```json
    {"rating": 5, "comment": "시터님이 너무 친절하고 펫을 잘 돌봐주셨어요!"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | reviewId | uuid | O | | 생성된 후기 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | rating | integer | O | | 평점 |
    ```json
    {"reviewId": "uuid-123", "bookingId": "uuid-booking", "rating": 5}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 필수 정보 누락 또는 유효하지 않은 형식 (평점 1~5) | 잘못된 입력값입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 보호자가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 409 | ALREADY_REVIEWED | 이미 해당 돌봄에 대한 후기가 작성됨 | 이미 후기를 작성했습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**:
        ```
        CareBooking.ownerId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 보호자만 후기를 작성할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### POST /api/v1/carebookings/{bookingId}/checkin
-   **설명**: 펫시터가 돌봄 시작 시 체크인 시간을 기록합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-04.3
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: ⚠️ Request body 미명시 — 에이전트가 임의 schema 정의 위험. PRD/변환 단계 디테일 보강 필요.
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | recordId | uuid | O | | 생성된 체크인/체크아웃 기록 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | type | enum | O | enum: CHECKIN|CHECKOUT | 기록 유형 |
    | timestamp | datetime | O | | 기록 시각 (UTC) |
    ```json
    {"recordId": "uuid-123", "bookingId": "uuid-booking", "type": "CHECKIN", "timestamp": "2024-07-20T09:00:00Z"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | ALREADY_CHECKED_IN | 이미 체크인 기록이 존재함 | 이미 체크인되었습니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 시터가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 시터만 체크인할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-08: 체크인 기록 없이 체크아웃을 시도하면 오류 메시지를 표시하고 체크아웃을 거부해야 한다.

### POST /api/v1/carebookings/{bookingId}/checkout
-   **설명**: 펫시터가 돌봄 종료 시 체크아웃 시간을 기록합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-04.3
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: ⚠️ Request body 미명시 — 에이전트가 임의 schema 정의 위험. PRD/변환 단계 디테일 보강 필요.
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | recordId | uuid | O | | 생성된 체크인/체크아웃 기록 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | type | enum | O | enum: CHECKIN|CHECKOUT | 기록 유형 |
    | timestamp | datetime | O | | 기록 시각 (UTC) |
    ```json
    {"recordId": "uuid-123", "bookingId": "uuid-booking", "type": "CHECKOUT", "timestamp": "2024-07-20T18:00:00Z"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | NO_CHECKIN_RECORD | 체크인 기록 없이 체크아웃을 시도함 | 체크인 기록이 없습니다 | 체크인 기록 없이 체크아웃을 시도하면, 시스템은 오류 메시지를 표시하고 체크아웃을 거부해야 한다. |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 시터가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 409 | ALREADY_CHECKED_OUT | 이미 체크아웃 기록이 존재함 | 이미 체크아웃되었습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 시터만 체크아웃할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-08: 체크인 기록 없이 체크아웃을 시도하면 오류 메시지를 표시하고 체크아웃을 거부해야 한다.

### GET /api/v1/carebookings/{bookingId}/timeline
-   **설명**: 진행 중이거나 완료된 돌봄의 체크인, 돌봄일지, 체크아웃 기록을 시간 순서대로 조회합니다.
-   **구현 서비스**: 돌봄 예약 서비스
-   **구현 Story**: Story-04.4
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | timelineEvents | array | O | item: TimelineEvent | 시간 순서대로 정렬된 돌봄 이벤트 목록 |
    ```json
    [{"type": "CHECKIN", "timestamp": "2024-07-20T09:00:00Z"}, {"type": "DAILY_LOG", "timestamp": "2024-07-20T12:00:00Z", "memo": "산책 완료", "imageUrl": "http://example.com/pet_walk.jpg"}, {"type": "CHECKOUT", "timestamp": "2024-07-20T18:00:00Z"}]
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄에 대한 권한 없음 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner, pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.ownerId == requester.userId || CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 보호자 또는 시터만 조회 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### GET /api/v1/carebookings/{bookingId}/walks
-   **설명**: 특정 돌봄 건의 산책 경로 기록을 지도로 조회합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-04.5
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | walkId | uuid | O | | 산책 기록 고유 식별자 |
    | startTime | datetime | O | | 산책 시작 시각 (UTC) |
    | endTime | datetime | O | | 산책 종료 시각 (UTC) |
    | pathPoints | array | O | item: WalkPathPoint | 산책 경로 GPS 좌표 목록 |
    ```json
    {"walkId": "uuid-123", "startTime": "2024-07-20T10:00:00Z", "endTime": "2024-07-20T10:30:00Z", "pathPoints": [{"latitude": 37.5, "longitude": 127.0}, {"latitude": 37.501, "longitude": 127.001}]}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄에 대한 권한 없음 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner, pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.ownerId == requester.userId || CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 보호자 또는 시터만 조회 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-13: 산책 경로 기록은 산책 시작·종료 버튼을 눌렀을 때만 활성화되어야 한다.

### POST /api/v1/carebookings/{bookingId}/walks/end
-   **설명**: 펫시터가 산책 종료 시 기록된 경로를 저장하고 보호자에게 지도로 표시합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-04.5
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | pathPoints | array | O | item: WalkPathPoint | 기록된 산책 경로 GPS 좌표 목록 |
    ```json
    {"pathPoints": [{"latitude": 37.5, "longitude": 127.0, "timestamp": "2024-07-20T10:00:00Z"}, {"latitude": 37.501, "longitude": 127.001, "timestamp": "2024-07-20T10:30:00Z"}]}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | walkId | uuid | O | | 종료된 산책 기록 고유 식별자 |
    | endTime | datetime | O | | 산책 종료 시각 (UTC) |
    | mapImageUrl | string | - | url | 산책 경로 지도 이미지 URL |
    ```json
    {"walkId": "uuid-123", "endTime": "2024-07-20T10:30:00Z", "mapImageUrl": "http://example.com/map.png"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | NOT_STARTED | 산책 경로 기록이 시작되지 않은 상태에서 종료 시도 | 산책 기록이 시작되지 않았습니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 시터가 아님 | 권한이 없습니다 | |
    | 404 | WALK_NOT_FOUND | 진행 중인 산책 기록을 찾을 수 없음 | 진행 중인 산책 기록을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 시터만 산책 경로 기록을 종료할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-13: 산책 경로 기록은 산책 시작·종료 버튼을 눌렀을 때만 활성화되어야 한다.

### POST /api/v1/carebookings/{bookingId}/walks/start
-   **설명**: 펫시터가 산책 시작 시 GPS를 통해 산책 경로 기록을 시작합니다.
-   **구현 서비스**: 사용자 인증 서비스
-   **구현 Story**: Story-04.5
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: ⚠️ Request body 미명시 — 에이전트가 임의 schema 정의 위험. PRD/변환 단계 디테일 보강 필요.
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | walkId | uuid | O | | 생성된 산책 기록 고유 식별자 |
    | startTime | datetime | O | | 산책 시작 시각 (UTC) |
    ```json
    {"walkId": "uuid-123", "startTime": "2024-07-20T10:00:00Z"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | ALREADY_STARTED | 이미 산책 경로 기록이 시작된 상태 | 이미 산책 기록이 시작되었습니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 시터가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 시터만 산책 경로 기록을 시작할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-13: 산책 경로 기록은 산책 시작·종료 버튼을 눌렀을 때만 활성화되어야 한다.

### GET /api/v1/carebookings/{bookingId}/dailysummary
-   **설명**: 특정 돌봄 건의 일일 돌봄 요약 카드를 조회합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-04.6
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | summaryId | uuid | O | | 일일 요약 카드 고유 식별자 |
    | summaryDate | date | O | | 요약 카드 날짜 |
    | mealNotes | string | - | | 식사 관련 메모 |
    | walkNotes | string | - | | 산책 관련 메모 |
    | poopNotes | string | - | | 배변 관련 메모 |
    | specialNotes | string | - | | 특이사항 메모 |
    | sentAt | datetime | - | | 요약 카드 발송 시각 (UTC) |
    ```json
    {"summaryId": "uuid-123", "summaryDate": "2024-07-20", "mealNotes": "사료 100g 섭취", "walkNotes": "오후 산책 완료", "poopNotes": "정상 배변 2회", "specialNotes": "컨디션 좋음", "sentAt": "2024-07-20T20:00:00Z"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄에 대한 권한 없음 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**:
        ```
        CareBooking.ownerId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 보호자만 조회 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### PATCH /api/v1/carebookings/{bookingId}/dailysummary/sendtime
-   **설명**: 펫시터가 일일 돌봄 요약 카드의 자동 발송 시간을 변경합니다.
-   **구현 서비스**: 결제 정산 서비스
-   **구현 Story**: Story-04.6
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | scheduledSendTime | string | O | HH:MM | 변경할 자동 발송 시간 (HH:MM) |
    ```json
    {"scheduledSendTime": "21:00"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | summaryId | uuid | O | | 관련 일일 요약 카드 고유 식별자 |
    | scheduledSendTime | string | O | | 변경된 자동 발송 시간 |
    ```json
    {"summaryId": "uuid-123", "scheduledSendTime": "21:00"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_TIME_FORMAT | 유효하지 않은 시간 형식 | 유효하지 않은 시간 형식입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 시터가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 시터만 발송 시간을 변경할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### POST /api/v1/sitters/registrations
-   **설명**: 펫시터 지망생이 시터로 활동하기 위해 필요한 정보를 등록하고 심사를 요청합니다.
-   **구현 서비스**: 돌봄 예약 서비스
-   **구현 Story**: Story-05.1
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
    | name | string | O | len<=50 | 시터 이름 |
    | experience | string | O | len<=255 | 경력 |
    | careStyle | string | - | len<=500 | 돌봄 스타일 |
    | availablePetTypes | array | O | item: string | 돌봄 가능한 동물 종류 |
    | location | string | O | len<=100 | 활동 지역 |
    ```json
    {"userId": "uuid-user", "name": "김시터", "experience": "2년", "careStyle": "친화적", "availablePetTypes": ["강아지"], "location": "서울"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | O | | 생성된 시터 고유 식별자 |
    | status | enum | O | enum: PENDING|APPROVED|REJECTED | 시터 심사 상태 |
    ```json
    {"sitterId": "uuid-123", "status": "PENDING"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 필수 정보 누락 또는 유효하지 않은 형식 | 잘못된 입력값입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 409 | ALREADY_REGISTERED | 이미 시터로 등록되었거나 심사 중인 상태 | 이미 시터로 등록되었거나 심사 중입니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**: (없음)
    -   **설명**: 로그인한 사용자만 시터 등록을 신청할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-17: 시터 검색 시 조건에 맞는 시터 목록을 2초 이내에 표시해야 한다.
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### PATCH /api/v1/sitters/{sitterId}/status
-   **설명**: 운영팀이 펫시터의 심사 상태를 승인 또는 거절로 변경합니다.
-   **구현 서비스**: 시터 관리 서비스
-   **구현 Story**: Story-05.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | O | | 시터 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | status | enum | O | enum: APPROVED|REJECTED | 변경할 시터 심사 상태 |
    ```json
    {"status": "APPROVED"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | O | | 시터 고유 식별자 |
    | status | enum | O | enum: PENDING|APPROVED|REJECTED | 변경된 시터 심사 상태 |
    ```json
    {"sitterId": "uuid-123", "status": "APPROVED"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_STATUS_TRANSITION | 현재 시터 상태에서 요청된 상태로 변경 불가 | 유효하지 않은 상태 변경입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ROLE | 운영팀 권한이 없음 | 권한이 없습니다 | |
    | 404 | SITTER_NOT_FOUND | sitterId에 해당하는 시터를 찾을 수 없음 | 시터를 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[admin]`
    -   **소유권 검사**: (없음)
    -   **설명**: 서비스 운영팀만 시터 심사 상태를 변경할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-17: 시터 검색 시 조건에 맞는 시터 목록을 2초 이내에 표시해야 한다.

### POST /api/v1/auth/social/google/login
-   **설명**: Google 계정을 통해 간편하게 서비스에 로그인합니다.
-   **구현 서비스**: 시터 관리 서비스
-   **구현 Story**: Story-06.1
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | idToken | string | O | | Google 인증 토큰 |
    ```json
    {"idToken": "google_id_token_string"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
    | accessToken | string | O | | JWT 액세스 토큰 |
    | refreshToken | string | O | | JWT 리프레시 토큰 |
    ```json
    {"userId": "uuid-user", "accessToken": "jwt_access_token", "refreshToken": "jwt_refresh_token"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_TOKEN | 유효하지 않은 Google 인증 토큰 | 유효하지 않은 인증 토큰입니다 | |
    | 500 | SOCIAL_SERVICE_ERROR | Google 인증 서비스 오류 | 소셜 로그인에 실패했습니다 | |
-   **인증/권한 (Authorization)**:
    -   🌐 익명 허용
    -   **필요 역할**: `[]`
    -   **소유권 검사**: (없음)
    -   **설명**: 인증이 필요하지 않습니다 (로그인 API).
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### POST /api/v1/auth/social/kakao/login
-   **설명**: 카카오 계정을 통해 간편하게 서비스에 로그인합니다.
-   **구현 서비스**: 돌봄 예약 서비스
-   **구현 Story**: Story-06.1
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | accessToken | string | O | | Kakao 액세스 토큰 |
    ```json
    {"accessToken": "kakao_access_token_string"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
    | accessToken | string | O | | JWT 액세스 토큰 |
    | refreshToken | string | O | | JWT 리프레시 토큰 |
    ```json
    {"userId": "uuid-user", "accessToken": "jwt_access_token", "refreshToken": "jwt_refresh_token"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_TOKEN | 유효하지 않은 Kakao 인증 토큰 | 유효하지 않은 인증 토큰입니다 | |
    | 500 | SOCIAL_SERVICE_ERROR | Kakao 인증 서비스 오류 | 소셜 로그인에 실패했습니다 | |
-   **인증/권한 (Authorization)**:
    -   🌐 익명 허용
    -   **필요 역할**: `[]`
    -   **소유권 검사**: (없음)
    -   **설명**: 인증이 필요하지 않습니다 (로그인 API).
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### PUT /api/v1/users/{userId}/role
-   **설명**: 신규 사용자가 회원가입 시 보호자 또는 시터 역할을 선택합니다.
-   **구현 서비스**: 돌봄 예약 서비스
-   **구현 Story**: Story-06.2
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | role | enum | O | enum: pet_owner|pet_sitter | 선택할 사용자 역할 |
    ```json
    {"role": "pet_owner"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
    | role | enum | O | enum: pet_owner|pet_sitter|admin | 변경된 사용자 역할 |
    ```json
    {"userId": "uuid-user", "role": "pet_owner"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_ROLE | 유효하지 않은 역할 선택 | 유효하지 않은 역할입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_OWNER | 본인 소유 사용자 정보 아님 | 권한이 없습니다 | |
    | 404 | USER_NOT_FOUND | userId에 해당하는 사용자를 찾을 수 없음 | 사용자를 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[]`
    -   **소유권 검사**:
        ```
        User.userId == requester.userId
        ```
    -   **설명**: 로그인한 사용자 본인만 역할을 변경할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### POST /api/v1/carebookings/{bookingId}/premeetings
-   **설명**: 펫 보호자가 돌봄 확정 전 시터와 반려동물이 미리 만날 수 있는 사전 산책 미팅을 예약합니다.
-   **구현 서비스**: 사용자 인증 서비스
-   **구현 Story**: Story-07.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | scheduledTime | datetime | O | future_datetime | 예정된 미팅 시각 (UTC) |
    ```json
    {"scheduledTime": "2024-07-18T15:00:00Z"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | meetingId | uuid | O | | 생성된 사전 미팅 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | status | enum | O | enum: PENDING|ACCEPTED|COMPLETED|CANCELLED | 미팅 상태 |
    ```json
    {"meetingId": "uuid-123", "bookingId": "uuid-booking", "status": "PENDING"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_MEETING_TIME | 유효하지 않은 미팅 시간 또는 이미 돌봄이 확정된 경우 | 유효하지 않은 미팅 시간입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 보호자가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**:
        ```
        CareBooking.ownerId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 보호자만 사전 미팅을 예약할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### PATCH /api/v1/premeetings/{meetingId}/status
-   **설명**: 펫시터가 사전 미팅 요청을 수락하거나 거절합니다.
-   **구현 서비스**: 돌봄 예약 서비스
-   **구현 Story**: Story-07.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | meetingId | uuid | O | | 사전 미팅 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | status | enum | O | enum: ACCEPTED|CANCELLED | 변경할 미팅 상태 (수락 또는 취소) |
    ```json
    {"status": "ACCEPTED"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | meetingId | uuid | O | | 사전 미팅 고유 식별자 |
    | status | enum | O | enum: PENDING|ACCEPTED|COMPLETED|CANCELLED | 변경된 미팅 상태 |
    ```json
    {"meetingId": "uuid-123", "status": "ACCEPTED"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_STATUS_TRANSITION | 현재 미팅 상태에서 요청된 상태로 변경 불가 | 유효하지 않은 상태 변경입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 미팅의 시터가 아님 | 권한이 없습니다 | |
    | 404 | MEETING_NOT_FOUND | meetingId에 해당하는 사전 미팅을 찾을 수 없음 | 사전 미팅을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        PreMeeting.sitterId == requester.userId
        ```
    -   **설명**: 해당 미팅의 시터만 상태를 변경할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### GET /api/v1/users/{userId}/dashboard/owner
-   **설명**: 펫 보호자 메인 화면에 필요한 시터 검색, 진행 중인 돌봄, 추천 시터 정보를 조회합니다.
-   **구현 서비스**: 펫 관리 서비스
-   **구현 Story**: Story-08.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterSearch | object | O | see SitterSearch | 시터 검색 필터 정보 |
    | ongoingCare | object | - | see OngoingCare | 진행 중인 돌봄 요약 정보 |
    | recommendedSitters | array | O | item: Sitter | 추천 시터 목록 |
    ```json
    {"sitterSearch": {"region": "서울", "date": "2024-07-20", "petType": "강아지"}, "ongoingCare": {"bookingId": "uuid-123", "sitterName": "김시터", "dailyLogArrived": true}, "recommendedSitters": [{"sitterId": "uuid-456", "name": "박시터", "rating": 4.8}]}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_OWNER | 본인 소유 대시보드 아님 | 권한이 없습니다 | |
    | 404 | USER_NOT_FOUND | userId에 해당하는 사용자를 찾을 수 없음 | 사용자를 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**:
        ```
        User.userId == requester.userId
        ```
    -   **설명**: 로그인한 보호자 본인만 조회 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### GET /api/v1/users/{userId}/dashboard/sitter
-   **설명**: 펫시터 메인 화면에 필요한 새로운 돌봄 신청, 예정된 돌봄 일정, 미확인 메시지 정보를 조회합니다.
-   **구현 서비스**: 펫 관리 서비스
-   **구현 Story**: Story-08.2
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | newBookings | array | O | item: CareBookingSummary | 새로운 돌봄 신청 목록 (최신순) |
    | upcomingSchedules | array | O | item: CareScheduleSummary | 예정된 돌봄 일정 목록 (최신순) |
    | unreadMessages | array | O | item: MessageSummary | 미확인 메시지 목록 (최신순) |
    ```json
    {"newBookings": [{"bookingId": "uuid-123", "ownerName": "이보호자", "petName": "멍멍이"}], "upcomingSchedules": [{"scheduleId": "uuid-456", "date": "2024-07-20", "type": "산책"}], "unreadMessages": [{"messageId": "uuid-789", "sender": "이보호자", "content": "안녕하세요"}]}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_OWNER | 본인 소유 대시보드 아님 | 권한이 없습니다 | |
    | 404 | USER_NOT_FOUND | userId에 해당하는 사용자를 찾을 수 없음 | 사용자를 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        User.userId == requester.userId
        ```
    -   **설명**: 로그인한 시터 본인만 조회 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### POST /api/v1/payments
-   **설명**: 펫 보호자가 돌봄 신청 시 돌봄비를 결제합니다.
-   **구현 서비스**: 펫 관리 서비스
-   **구현 Story**: Story-09.1
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | payerId | uuid | O | | 결제자 고유 식별자 |
    | amount | integer | O | >0 | 결제 금액 (원) |
    | currency | enum | O | enum: KRW | 결제 통화 |
    | method | enum | O | enum: CREDIT_CARD|BANK_TRANSFER|KAKAO_PAY|NAVER_PAY | 결제 수단 |
    | cardNumber | string | - | regex:^\\d{16}$ | 카드 번호 (예시) |
    | expiryDate | string | - | MM/YY | 카드 유효 기간 (예시) |
    | cvc | string | - | len=3 | 카드 CVC (예시) |
    ```json
    {"bookingId": "uuid-booking", "payerId": "uuid-owner", "amount": 50000, "currency": "KRW", "method": "CREDIT_CARD", "cardNumber": "****-****-****-1234", "expiryDate": "12/25", "cvc": "123"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | paymentId | uuid | O | | 생성된 결제 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | status | enum | O | enum: PENDING|COMPLETED|FAILED|REFUNDED | 결제 상태 |
    | amount | integer | O | | 결제 금액 |
    ```json
    {"paymentId": "uuid-123", "bookingId": "uuid-booking", "status": "COMPLETED", "amount": 50000}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_PAYMENT_INFO | 결제 금액, 결제 수단 등 정보가 유효하지 않음 | 잘못된 결제 정보입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 409 | ALREADY_PAID | 이미 결제 완료된 돌봄 | 이미 결제된 돌봄입니다 | |
    | 500 | PAYMENT_FAILED | 결제 시스템 오류 또는 카드 승인 실패 | 결제에 실패했습니다 | |
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**: (없음)
    -   **설명**: 로그인한 보호자만 결제할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**: (전 시스템 정책 모두 적용)

### POST /api/v1/payments/{paymentId}/settle
-   **설명**: 돌봄이 완료된 후 시스템이 보관된 금액을 시터에게 정산하여 지급합니다.
-   **구현 서비스**: 돌봄 예약 서비스
-   **구현 Story**: Story-09.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | paymentId | uuid | O | | 결제 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: ⚠️ Request body 미명시 — 에이전트가 임의 schema 정의 위험. PRD/변환 단계 디테일 보강 필요.
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | settlementId | uuid | O | | 생성된 정산 고유 식별자 |
    | paymentId | uuid | O | | 관련 결제 고유 식별자 |
    | sitterId | uuid | O | | 정산 받을 시터 고유 식별자 |
    | amount | integer | O | | 정산 금액 |
    | status | enum | O | enum: PENDING|COMPLETED|FAILED | 정산 상태 |
    ```json
    {"settlementId": "uuid-123", "paymentId": "uuid-payment", "sitterId": "uuid-sitter", "amount": 45000, "status": "COMPLETED"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_PAYMENT_STATUS | 결제 상태가 완료(COMPLETED)가 아님 | 정산할 수 없는 결제 상태입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ROLE | 운영팀 권한이 없음 | 권한이 없습니다 | |
    | 404 | PAYMENT_NOT_FOUND | paymentId에 해당하는 결제를 찾을 수 없음 | 결제를 찾을 수 없습니다 | |
    | 500 | SETTLEMENT_FAILED | 정산 시스템 오류 또는 은행 이체 실패 | 정산에 실패했습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[admin]`
    -   **소유권 검사**: (없음)
    -   **설명**: 서비스 운영팀만 정산을 실행할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-12: 분쟁이 접수된 돌봄 건에 대해서는 해당 시터의 정산 지급을 일시적으로 보류해야 한다.

### POST /api/v1/carebookings/{bookingId}/cancel
-   **설명**: 펫 보호자 또는 시터가 돌봄을 취소합니다. 환불 규정에 따라 처리됩니다.
-   **구현 서비스**: 시터 관리 서비스
-   **구현 Story**: Story-09.2
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | reason | string | - | len<=255 | 취소 사유 |
    ```json
    {"reason": "개인 사정으로 인한 취소"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 취소된 돌봄 예약 고유 식별자 |
    | status | enum | O | enum: CANCELLED | 돌봄 예약 상태 |
    | refundAmount | integer | O | >=0 | 환불 금액 (원) |
    ```json
    {"bookingId": "uuid-booking", "status": "CANCELLED", "refundAmount": 50000}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_CANCELLATION_TIME | 돌봄 시작 시간 이후 취소 시도 | 돌봄 시작 후에는 취소할 수 없습니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄에 대한 권한 없음 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 409 | ALREADY_CANCELLED | 이미 취소된 돌봄 | 이미 취소된 돌봄입니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner, pet_sitter]`
    -   **소유권 검사**:
        ```
        CareBooking.ownerId == requester.userId || CareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 보호자 또는 시터만 취소할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-02: 돌봄 시작 24시간 이내에 보호자가 취소하면 돌봄비의 절반을 환불해야 한다.
    -   POL-03: 돌봄 시작 24시간 전까지 보호자가 취소하면 전액을 환불해야 한다.
    -   POL-04: 시터가 돌봄을 취소하면 언제든 보호자에게 전액을 환불하고, 같은 날짜에 가능한 다른 시터를 추천해야 한다.

### GET /api/v1/sitters/{sitterId}/earnings
-   **설명**: 펫시터의 이번 달 수입, 지급 예정 금액 및 과거 정산 내역을 조회합니다.
-   **구현 서비스**: 돌봄 일정 서비스
-   **구현 Story**: Story-09.3
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | O | | 시터 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | currentMonthIncome | integer | O | >=0 | 이번 달 총 수입 |
    | payoutDue | integer | O | >=0 | 지급 예정 금액 |
    | pastSettlements | array | O | item: SettlementSummary | 과거 정산 내역 목록 |
    ```json
    {"currentMonthIncome": 150000, "payoutDue": 100000, "pastSettlements": [{"settlementId": "uuid-1", "amount": 50000, "date": "2024-06-01"}]}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_OWNER | 본인 소유 시터 정보 아님 | 권한이 없습니다 | |
    | 404 | SITTER_NOT_FOUND | sitterId에 해당하는 시터를 찾을 수 없음 | 시터를 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        Sitter.sitterId == requester.userId
        ```
    -   **설명**: 로그인한 시터 본인만 조회 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-12: 분쟁이 접수된 돌봄 건에 대해서는 해당 시터의 정산 지급을 일시적으로 보류해야 한다.
    -   POL-17: 시터 검색 시 조건에 맞는 시터 목록을 2초 이내에 표시해야 한다.

### POST /api/v1/carebookings/{bookingId}/disputes
-   **설명**: 펫 보호자가 돌봄 과정에서 발생한 문제에 대해 분쟁을 접수합니다.
-   **구현 서비스**: 돌봄 진행 서비스
-   **구현 Story**: Story-11.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | description | string | O | len<=1000 | 분쟁 내용 |
    ```json
    {"description": "시터가 약속된 시간보다 늦게 도착했습니다."}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | disputeId | uuid | O | | 생성된 분쟁 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | status | enum | O | enum: OPEN|IN_PROGRESS|RESOLVED | 분쟁 상태 |
    ```json
    {"disputeId": "uuid-123", "bookingId": "uuid-booking", "status": "OPEN"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_INPUT | 분쟁 내용 누락 또는 유효하지 않은 형식 | 잘못된 입력값입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 돌봄의 보호자가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_NOT_FOUND | bookingId에 해당하는 돌봄을 찾을 수 없음 | 돌봄을 찾을 수 없습니다 | |
    | 409 | ALREADY_DISPUTED | 이미 해당 돌봄에 대한 분쟁이 접수됨 | 이미 분쟁이 접수되었습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**:
        ```
        CareBooking.ownerId == requester.userId
        ```
    -   **설명**: 해당 돌봄의 보호자만 분쟁을 접수할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-12: 분쟁이 접수된 돌봄 건에 대해서는 해당 시터의 정산 지급을 일시적으로 보류해야 한다.

### PATCH /api/v1/disputes/{disputeId}/status
-   **설명**: 운영팀이 분쟁의 상태를 변경합니다 (예: 해결됨).
-   **구현 서비스**: 분쟁 관리 서비스
-   **구현 Story**: Story-11.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | disputeId | uuid | O | | 분쟁 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | status | enum | O | enum: IN_PROGRESS|RESOLVED | 변경할 분쟁 상태 |
    | resolutionDetails | string | - | len<=1000 | 분쟁 해결 상세 내용 |
    ```json
    {"status": "RESOLVED", "resolutionDetails": "시터에게 경고 조치 및 보호자에게 50% 환불"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | disputeId | uuid | O | | 분쟁 고유 식별자 |
    | status | enum | O | enum: OPEN|IN_PROGRESS|RESOLVED | 변경된 분쟁 상태 |
    ```json
    {"disputeId": "uuid-123", "status": "RESOLVED"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_STATUS_TRANSITION | 현재 분쟁 상태에서 요청된 상태로 변경 불가 | 유효하지 않은 상태 변경입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ROLE | 운영팀 권한이 없음 | 권한이 없습니다 | |
    | 404 | DISPUTE_NOT_FOUND | disputeId에 해당하는 분쟁을 찾을 수 없음 | 분쟁을 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[admin]`
    -   **소유권 검사**: (없음)
    -   **설명**: 서비스 운영팀만 분쟁 상태를 변경할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-12: 분쟁이 접수된 돌봄 건에 대해서는 해당 시터의 정산 지급을 일시적으로 보류해야 한다.

### GET /api/v1/users/{userId}/favorite-sitters
-   **설명**: 이전에 돌봄을 받았던 단골 시터 목록을 조회합니다.
-   **구현 서비스**: 돌봄 예약 서비스
-   **구현 Story**: Story-12.1
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**: (본문 없음)
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | favoriteSitters | array | O | item: SitterSummary | 단골 시터 목록 |
    ```json
    [{"sitterId": "uuid-123", "name": "김시터", "profileImageUrl": "http://example.com/sitter.jpg"}]
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_OWNER | 본인 소유 단골 시터 목록 아님 | 권한이 없습니다 | |
    | 404 | USER_NOT_FOUND | userId에 해당하는 사용자를 찾을 수 없음 | 사용자를 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**:
        ```
        User.userId == requester.userId
        ```
    -   **설명**: 로그인한 보호자 본인만 조회 가능합니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### POST /api/v1/recurring-carebookings
-   **설명**: 펫 보호자가 매주 특정 요일에 반복되는 정기 돌봄을 신청합니다.
-   **구현 서비스**: 사용자 인증 서비스
-   **구현 Story**: Story-12.2
-   **경로 파라미터 (Path Params)**: (없음)
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | ownerId | uuid | O | | 펫 보호자 고유 식별자 |
    | sitterId | uuid | O | | 펫시터 고유 식별자 |
    | petId | uuid | O | | 돌봄 받을 펫 고유 식별자 |
    | careType | enum | O | enum: BOARDING|VISITING | 돌봄 유형 (위탁/방문) |
    | repeatDays | array | O | item: enum:MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY|SUNDAY | 반복 요일 목록 |
    | startTime | string | O | HH:MM | 돌봄 시작 시간 |
    | endTime | string | O | HH:MM | 돌봄 종료 시간 |
    | startDate | date | O | YYYY-MM-DD | 정기 돌봄 시작일 |
    | endDate | date | - | YYYY-MM-DD | 정기 돌봄 종료일 (선택 사항) |
    | paymentMethodId | string | O | | 자동 결제에 사용될 결제 수단 ID |
    ```json
    {"ownerId": "uuid-owner", "sitterId": "uuid-sitter", "petId": "uuid-pet", "careType": "VISITING", "repeatDays": ["MONDAY", "WEDNESDAY", "FRIDAY"], "startTime": "10:00", "endTime": "12:00", "startDate": "2024-08-01", "endDate": "2024-12-31", "paymentMethodId": "pm_123abc"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 201 Created
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | recurringBookingId | uuid | O | | 생성된 정기 돌봄 예약 고유 식별자 |
    | status | enum | O | enum: ACTIVE|PAUSED|CANCELLED | 정기 돌봄 상태 |
    ```json
    {"recurringBookingId": "uuid-123", "status": "ACTIVE"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_SCHEDULE | 반복 요일, 시작일, 종료일 등 일정 정보가 유효하지 않음 | 유효하지 않은 정기 돌봄 일정입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 404 | SITTER_NOT_FOUND | sitterId에 해당하는 시터를 찾을 수 없음 | 시터를 찾을 수 없습니다 | |
    | 500 | PAYMENT_FAILED | 자동 결제 수단 등록 실패 또는 초기 결제 실패 | 결제 수단 등록 또는 초기 결제에 실패했습니다 | |
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_owner]`
    -   **소유권 검사**: (없음)
    -   **설명**: 로그인한 보호자만 정기 돌봄을 신청할 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-05: 정기 돌봄 결제는 매주 자동으로 등록된 결제 수단으로 이루어져야 한다.
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### PATCH /api/v1/recurring-carebookings/{recurringBookingId}/sessions/{sessionId}/skip
-   **설명**: 펫시터가 정기 돌봄 중 특정 회차에 돌봄이 불가능할 경우 해당 회차를 건너뛰도록 등록합니다.
-   **구현 서비스**: 분쟁 관리 서비스
-   **구현 Story**: Story-12.3
-   **경로 파라미터 (Path Params)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | recurringBookingId | uuid | O | | 정기 돌봄 예약 고유 식별자 |
    | sessionId | uuid | O | | 정기 돌봄 회차 고유 식별자 |
-   **쿼리 파라미터 (Query Params)**: (없음)
-   **요청 본문 (Request body)**:
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | skipReason | string | - | len<=255 | 회차 건너뛰기 사유 |
    ```json
    {"skipReason": "개인 사정으로 인한 불참"}
    ```
-   **응답 본문 (Response body)**:
    **Status**: 200 OK
    | 이름 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sessionId | uuid | O | | 건너뛴 회차 고유 식별자 |
    | status | enum | O | enum: SCHEDULED|SKIPPED|COMPLETED|CANCELLED | 변경된 회차 상태 |
    ```json
    {"sessionId": "uuid-session", "status": "SKIPPED"}
    ```
-   **에러 응답 (Error cases)**:
    | Status | Code | 조건 | 메시지 | PRD 발췌 |
    |--------|------|------|--------|----------|
    | 400 | INVALID_SESSION_STATUS | 이미 시작되었거나 취소된 회차를 건너뛰려 함 | 이미 처리되었거나 유효하지 않은 회차입니다 | |
    | 401 | AUTH_REQUIRED | JWT 누락 또는 만료 | 인증이 필요합니다 | |
    | 403 | FORBIDDEN_ACCESS | 해당 정기 돌봄의 시터가 아님 | 권한이 없습니다 | |
    | 404 | BOOKING_OR_SESSION_NOT_FOUND | recurringBookingId 또는 sessionId에 해당하는 정기 돌봄/회차를 찾을 수 없음 | 정기 돌봄 또는 회차를 찾을 수 없습니다 | |
    | 500 | INTERNAL_SERVER_ERROR | 서버 내부 오류 발생 | 요청을 처리할 수 없습니다 | |
    ⚠️ 리소스 없음 응답 (404) 누락
-   **인증/권한 (Authorization)**:
    -   🔒 인증 필요
    -   **필요 역할**: `[pet_sitter]`
    -   **소유권 검사**:
        ```
        RecurringCareBooking.sitterId == requester.userId
        ```
    -   **설명**: 해당 정기 돌봄의 시터만 회차를 건너뛸 수 있습니다.
-   **에러 응답 가이드**:
    | HTTP | 의미 | 발생 조건 |
    |------|------|----------|
    | 400 | Bad Request | 요청 본문 검증 실패 |
    | 401 | Unauthorized | JWT 누락/만료 |
    | 403 | Forbidden | 권한 부족 (예: 본인 소유 아닌 리소스) |
    | 404 | Not Found | 리소스 없음 (예: 잘못된 path id) |
    | 422 | Unprocessable | 비즈니스 규칙 위반 |
-   **연관 Policy**:
    -   POL-05: 정기 돌봄 결제는 매주 자동으로 등록된 결제 수단으로 이루어져야 한다.

---

## 2. Entities

### AuthToken (ID: ENT-01)
-   **설명**: 사용자 인증에 사용되는 액세스 및 리프레시 토큰 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | tokenId | uuid | O | | 토큰 고유 식별자 |
    | userId | uuid | O | | 관련 사용자 고유 식별자 |
    | accessToken | string | O | | 액세스 토큰 |
    | refreshToken | string | O | | 리프레시 토큰 |
    | expiresAt | datetime | O | | 토큰 만료 시각 (UTC) |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: inferred
    -   `related_stories`:
        - story_06_1: "시스템은 인증 성공 후 서비스로 리다이렉트하고 로그인 상태를 유지한다."
-   **제약 Policy**: (없음)

### CareBooking (ID: ENT-02)
-   **설명**: 펫 보호자와 시터 간의 돌봄 예약 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | bookingId | uuid | O | | 돌봄 예약 고유 식별자 |
    | ownerId | uuid | O | | 펫 보호자 고유 식별자 |
    | sitterId | uuid | O | | 펫시터 고유 식별자 |
    | petId | uuid | O | | 돌봄 받을 펫 고유 식별자 |
    | careType | enum | O | enum: BOARDING|VISITING | 돌봄 유형 (위탁/방문) |
    | startDate | date | O | | 돌봄 시작 날짜 |
    | endDate | date | O | | 돌봄 종료 날짜 |
    | startTime | string | - | HH:MM | 방문 돌봄 시작 시간 (방문 돌봄 시) |
    | endTime | string | - | HH:MM | 방문 돌봄 종료 시간 (방문 돌봄 시) |
    | requests | string | - | len<=500 | 보호자의 요청사항 |
    | status | enum | O | enum: PENDING|ACCEPTED|REJECTED|COMPLETED|CANCELLED|DISPUTED | 돌봄 예약 상태 |
    | totalAmount | integer | - | >=0 | 총 돌봄 비용 (원) |
    | paymentStatus | enum | - | enum: PENDING|COMPLETED|REFUNDED | 결제 상태 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_09_1: "보호자가 돌봄 신청 시 돌봄비를 미리 결제하고, 시스템은 이 금액을 보관하다가 돌봄 완료 후 시터에게 정산하여 지급함으로써 안전하고 투명한 거래…"
        - story_03_3: "보호자가 돌봄을 신청하면, 시스템은 시터에게 즉시 알림을 발송해야 한다."
-   **제약 Policy**:
    -   POL-11: 돌봄 신청 시 결제가 완료되지 않으면 예약이 확정되지 않도록 해야 한다.
    -   POL-14: 시터가 하루(24시간) 이내에 돌봄 신청에 응답이 없을 경우 보호자에게 '다른 시터도 찾아보세요' 알림을 발송해야 한다.

### CareSchedule (ID: ENT-03)
-   **설명**: 펫의 건강 관리 및 일상 돌봄을 위한 일정 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | scheduleId | uuid | O | | 돌봄 일정 고유 식별자 |
    | petId | uuid | O | | 관련 펫 고유 식별자 |
    | userId | uuid | O | | 일정 등록 사용자 고유 식별자 |
    | type | enum | O | enum: VACCINATION|WALK|FEEDING|GROOMING|MEDICATION|ETC | 일정 종류 |
    | date | date | O | | 일정 날짜 |
    | time | string | - | HH:MM | 일정 시간 |
    | notificationEnabled | boolean | O | | 알림 설정 활성화 여부 |
    | isRecurring | boolean | O | | 반복 일정 여부 |
    | repeatEndDate | date | - | | 반복 일정 종료일 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_02_1: "펫 보호자는 펫의 건강 관리 및 일상 돌봄을 위해 예방 접종, 산책, 급여 등의 일정을 등록하여 중요한 돌봄 활동을 놓치지 않고 체계적으로 관리…"
-   **제약 Policy**:
    -   POL-06: 과거 날짜로 일정을 등록하려 하거나, 필수 정보(일정 종류, 날짜)가 누락되면 저장 요청을 거부해야 한다.

### CheckinCheckoutRecord (ID: ENT-04)
-   **설명**: 펫시터의 돌봄 시작 및 종료 시간 기록
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | recordId | uuid | O | | 기록 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | sitterId | uuid | O | | 기록한 시터 고유 식별자 |
    | type | enum | O | enum: CHECKIN|CHECKOUT | 기록 유형 (체크인/체크아웃) |
    | timestamp | datetime | O | | 기록 시각 (UTC) |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_04_3: "펫시터는 돌봄 시작 및 종료 시 앱에서 체크인/체크아웃 기능을 사용하여 시간을 기록하여 돌봄 시간 관련 분쟁 발생 시 객관적인 근거를 제공하고…"
-   **제약 Policy**:
    -   POL-08: 체크인 기록 없이 체크아웃을 시도하면 오류 메시지를 표시하고 체크아웃을 거부해야 한다.

### DailyLog (ID: ENT-05)
-   **설명**: 펫시터가 작성하는 펫 돌봄일지 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | logId | uuid | O | | 돌봄일지 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | sitterId | uuid | O | | 작성한 시터 고유 식별자 |
    | petId | uuid | O | | 관련 펫 고유 식별자 |
    | memo | string | O | len<=500 | 돌봄일지 메모 |
    | imageUrl | string | - | url | 펫 사진 URL |
    | logTime | datetime | O | | 돌봄일지 작성 시각 (UTC) |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_04_1: "펫시터는 돌봄 진행 중에 펫의 사진과 짧은 메모를 포함한 돌봄일지를 작성하여 보호자에게 전송하여 보호자가 펫의 상태를 실시간으로 확인하고 안심할…"
-   **제약 Policy**: (없음)

### DailySummary (ID: ENT-06)
-   **설명**: 하루 돌봄이 끝난 후 생성되는 요약 카드 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | summaryId | uuid | O | | 요약 카드 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | ownerId | uuid | O | | 펫 보호자 고유 식별자 |
    | sitterId | uuid | O | | 펫시터 고유 식별자 |
    | summaryDate | date | O | | 요약 카드 날짜 |
    | mealNotes | string | - | len<=255 | 식사 관련 메모 |
    | walkNotes | string | - | len<=255 | 산책 관련 메모 |
    | poopNotes | string | - | len<=255 | 배변 관련 메모 |
    | specialNotes | string | - | len<=500 | 특이사항 메모 |
    | sentAt | datetime | - | | 요약 카드 발송 시각 (UTC) |
    | scheduledSendTime | string | O | HH:MM | 예정된 자동 발송 시간 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_04_6: "하루 돌봄이 끝난 후 식사, 산책, 배변, 특이사항이 요약된 카드를 자동으로 수신하여 펫의 하루를 간편하게 파악하고 안심할 수 있도록 한다."
-   **제약 Policy**: (없음)

### Dispute (ID: ENT-07)
-   **설명**: 돌봄 과정에서 발생한 문제에 대한 분쟁 접수 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | disputeId | uuid | O | | 분쟁 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | reporterId | uuid | O | | 분쟁 접수자 고유 식별자 |
    | description | string | O | len<=1000 | 분쟁 내용 |
    | status | enum | O | enum: OPEN|IN_PROGRESS|RESOLVED | 분쟁 상태 |
    | filedAt | datetime | O | | 분쟁 접수 시각 (UTC) |
    | resolvedAt | datetime | - | | 분쟁 해결 시각 (UTC) |
    | resolutionDetails | string | - | len<=1000 | 분쟁 해결 상세 내용 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_11_1: "펫 보호자는 돌봄 과정에서 문제가 발생했을 때 해당 돌봄 건에서 직접 분쟁을 접수하여 운영팀의 중재를 통해 문제를 해결하고, 시터의 지급이 보류…"
-   **제약 Policy**: (없음)

### Notification (ID: ENT-08)
-   **설명**: 사용자에게 발송되는 알림 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | notificationId | uuid | O | | 알림 고유 식별자 |
    | userId | uuid | O | | 수신 사용자 고유 식별자 |
    | type | enum | O | enum: CARE_SCHEDULE|BOOKING_REQUEST|BOOKING_ACCEPTED|DAILY_LOG|SITTER_RESPONSE_REMINDER|SITTER_APPROVED|PRE_MEETING|RECURRING_SKIP|REFUND | 알림 유형 |
    | message | string | O | len<=500 | 알림 메시지 내용 |
    | isRead | boolean | O | | 읽음 여부 |
    | createdAt | datetime | O | | 알림 생성 시각 (UTC) |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: inferred
    -   `related_stories`:
        - story_02_1: "시스템은 일정을 성공적으로 저장하고, 설정된 시간에 푸시 알림을 발송해야 한다."
        - story_04_1: "펫시터가 돌봄일지를 작성하고 전송하면, 시스템은 보호자에게 실시간으로 알림을 발송해야 한다."
        - story_03_3: "보호자가 돌봄을 신청하면, 시스템은 시터에게 즉시 알림을 발송해야 한다."
-   **제약 Policy**: (없음)

### Payment (ID: ENT-09)
-   **설명**: 돌봄 서비스 결제 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | paymentId | uuid | O | | 결제 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | payerId | uuid | O | | 결제자 고유 식별자 |
    | payeeId | uuid | O | | 수취인 고유 식별자 (시터) |
    | amount | integer | O | >0 | 결제 금액 (원) |
    | currency | enum | O | enum: KRW | 결제 통화 |
    | method | enum | O | enum: CREDIT_CARD|BANK_TRANSFER|KAKAO_PAY|NAVER_PAY | 결제 수단 |
    | status | enum | O | enum: PENDING|COMPLETED|FAILED|REFUNDED | 결제 상태 |
    | transactionId | string | - | | 결제 시스템 거래 ID |
    | paidAt | datetime | - | | 결제 시각 (UTC) |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_09_1: "보호자가 돌봄 신청 시 돌봄비를 미리 결제하고, 시스템은 이 금액을 보관하다가 돌봄 완료 후 시터에게 정산하여 지급함으로써 안전하고 투명한 거래…"
-   **제약 Policy**: (없음)

### Pet (ID: ENT-10)
-   **설명**: 펫의 기본 정보 및 건강 기록
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | petId | uuid | O | | 펫 고유 식별자 |
    | ownerId | uuid | O | | 펫 보호자 고유 식별자 |
    | name | string | O | len<=20 | 펫 이름 |
    | species | string | O | | 펫 종 |
    | breed | string | - | | 펫 품종 |
    | birthDate | date | O | YYYY-MM-DD | 펫 생년월일 |
    | gender | enum | O | enum: MALE|FEMALE|UNKNOWN | 펫 성별 |
    | neutered | boolean | O | | 중성화 여부 |
    | personality | string | - | len<=255 | 펫 성격 |
    | walkHabits | string | - | len<=255 | 산책 습관 |
    | notes | string | - | len<=500 | 주의할 점 |
    | medicalHistory | string | - | len<=500 | 병력 메모 |
    | profileImageUrl | string | - | url | 펫 프로필 이미지 URL |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_01_1: "펫 보호자는 새로운 펫을 등록하거나 기존 펫 정보를 업데이트할 때 펫의 기본 정보(이름, 종, 생년월일, 성별, 중성화 여부 등)와 건강 기록(…"
-   **제약 Policy**:
    -   POL-07: 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우 중복 등록을 방지해야 한다.
    -   POL-09: 펫 프로필 등록 및 수정 시 모든 필수 정보(이름, 종, 생년월일)가 유효하게 입력되지 않으면 저장 요청을 거부해야 한다.
    -   POL-18: 펫 프로필 화면에 업데이트된 정보를 1초 이내에 표시해야 한다.

### PreMeeting (ID: ENT-11)
-   **설명**: 돌봄 확정 전 시터와 보호자 간의 사전 미팅 예약 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | meetingId | uuid | O | | 사전 미팅 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | ownerId | uuid | O | | 펫 보호자 고유 식별자 |
    | sitterId | uuid | O | | 펫시터 고유 식별자 |
    | scheduledTime | datetime | O | | 예정된 미팅 시각 (UTC) |
    | status | enum | O | enum: PENDING|ACCEPTED|COMPLETED|CANCELLED | 미팅 상태 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_07_1: "펫 보호자는 돌봄 확정 전 시터와 반려동물이 미리 만날 수 있는 사전 산책 미팅을 예약하여 돌봄 중 발생할 수 있는 사고를 예방하고 상호 신뢰를…"
-   **제약 Policy**: (없음)

### RecurringCareBooking (ID: ENT-12)
-   **설명**: 매주 특정 요일에 반복되는 정기 돌봄 예약 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | recurringBookingId | uuid | O | | 정기 돌봄 예약 고유 식별자 |
    | ownerId | uuid | O | | 펫 보호자 고유 식별자 |
    | sitterId | uuid | O | | 펫시터 고유 식별자 |
    | petId | uuid | O | | 돌봄 받을 펫 고유 식별자 |
    | careType | enum | O | enum: BOARDING|VISITING | 돌봄 유형 (위탁/방문) |
    | repeatDays | array | O | item: enum:MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY|SUNDAY | 반복 요일 목록 |
    | startTime | string | O | HH:MM | 돌봄 시작 시간 |
    | endTime | string | O | HH:MM | 돌봄 종료 시간 |
    | startDate | date | O | | 정기 돌봄 시작일 |
    | endDate | date | - | | 정기 돌봄 종료일 |
    | paymentMethodId | string | O | | 자동 결제에 사용될 결제 수단 ID |
    | status | enum | O | enum: ACTIVE|PAUSED|CANCELLED | 정기 돌봄 상태 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_12_2: "펫 보호자는 매주 특정 요일에 반복되는 정기 돌봄을 신청하고 결제도 매주 자동으로 이루어지도록 하여 반복적인 돌봄 관리에 드는 시간과 노력을 절…"
-   **제약 Policy**:
    -   POL-05: 정기 돌봄 결제는 매주 자동으로 등록된 결제 수단으로 이루어져야 한다.

### RecurringCareBookingSession (ID: ENT-13)
-   **설명**: 정기 돌봄 예약의 개별 회차 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sessionId | uuid | O | | 회차 고유 식별자 |
    | recurringBookingId | uuid | O | | 관련 정기 돌봄 예약 고유 식별자 |
    | scheduledDate | date | O | | 예정된 돌봄 날짜 |
    | sitterId | uuid | O | | 배정된 시터 고유 식별자 |
    | status | enum | O | enum: SCHEDULED|SKIPPED|COMPLETED|CANCELLED | 회차 상태 |
    | skipReason | string | - | len<=255 | 회차 건너뛰기 사유 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: inferred
    -   `related_stories`:
        - story_12_3: "펫시터는 정기 돌봄 중 특정 회차에 돌봄이 불가능할 경우 보호자에게 미리 알리고, 해당 회차를 건너뛰거나 대체 시터를 제안하여 돌봄 공백을 방지…"
-   **제약 Policy**: (없음)

### Refund (ID: ENT-14)
-   **설명**: 돌봄 취소 시 발생하는 환불 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | refundId | uuid | O | | 환불 고유 식별자 |
    | paymentId | uuid | O | | 관련 결제 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | amount | integer | O | >=0 | 환불 금액 (원) |
    | reason | string | - | len<=255 | 환불 사유 |
    | refundedAt | datetime | O | | 환불 처리 시각 (UTC) |
    | status | enum | O | enum: PENDING|COMPLETED|FAILED | 환불 상태 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_09_2: "펫 보호자는 돌봄을 취소할 경우 정해진 환불 규정에 따라 돌봄비를 환불받고, 시터가 취소할 경우 전액 환불 및 대체 시터 추천을 받아 예측 불가…"
-   **제약 Policy**:
    -   POL-02: 돌봄 시작 24시간 이내에 보호자가 취소하면 돌봄비의 절반을 환불해야 한다.
    -   POL-03: 돌봄 시작 24시간 전까지 보호자가 취소하면 전액을 환불해야 한다.
    -   POL-04: 시터가 돌봄을 취소하면 언제든 보호자에게 전액을 환불하고, 같은 날짜에 가능한 다른 시터를 추천해야 한다.

### Review (ID: ENT-15)
-   **설명**: 펫 보호자가 시터에게 작성하는 후기 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | reviewId | uuid | O | | 후기 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | sitterId | uuid | O | | 후기 대상 시터 고유 식별자 |
    | reviewerId | uuid | O | | 후기 작성자 고유 식별자 (보호자) |
    | rating | integer | O | 1~5 | 평점 (1~5점) |
    | comment | string | - | len<=1000 | 후기 내용 |
    | createdAt | datetime | O | | 후기 작성 시각 (UTC) |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_04_2: "펫 보호자는 돌봄 서비스가 완료된 후 시터에 대한 후기를 작성하여 다른 보호자들이 시터를 선택하는 데 도움을 주고, 시터의 신뢰도를 높일 수 있…"
-   **제약 Policy**: (없음)

### Settlement (ID: ENT-16)
-   **설명**: 시터에게 지급되는 정산 내역 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | settlementId | uuid | O | | 정산 고유 식별자 |
    | paymentId | uuid | O | | 관련 결제 고유 식별자 |
    | sitterId | uuid | O | | 정산 받을 시터 고유 식별자 |
    | amount | integer | O | >0 | 정산 금액 (원) |
    | settlementDate | date | O | | 정산 처리 날짜 |
    | status | enum | O | enum: PENDING|COMPLETED|FAILED | 정산 상태 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_09_3: "펫시터는 마이페이지에서 이번 달 수입과 지급 예정 금액을 확인하여 자신의 활동에 대한 재정 상태를 투명하게 파악하고 관리할 수 있다."
        - story_09_1: "시스템은 이 금액을 보관하다가 돌봄 완료 후 시터에게 정산하여 지급함으로써 안전하고 투명한 거래를 보장한다."
-   **제약 Policy**:
    -   POL-12: 분쟁이 접수된 돌봄 건에 대해서는 해당 시터의 정산 지급을 일시적으로 보류해야 한다.

### Sitter (ID: ENT-17)
-   **설명**: 펫시터의 프로필 및 활동 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | sitterId | uuid | O | | 시터 고유 식별자 |
    | userId | uuid | O | | 관련 사용자 고유 식별자 |
    | name | string | O | len<=50 | 시터 이름 |
    | profileImageUrl | string | - | url | 시터 프로필 사진 URL |
    | experience | string | O | len<=255 | 경력 |
    | careStyle | string | - | len<=500 | 돌봄 스타일 소개 |
    | availablePetTypes | array | O | item: string | 돌봄 가능한 동물 종류 |
    | availableDates | array | - | item: date | 돌봄 가능한 날짜 |
    | location | string | O | len<=100 | 활동 지역 |
    | status | enum | O | enum: PENDING|APPROVED|REJECTED | 시터 심사 상태 |
    | careTypesOffered | array | - | item: string | 이수한 돌봄 유형 뱃지 목록 |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_03_1: "펫 보호자는 펫 돌봄이 필요할 때 지역, 날짜, 동물 종류를 기준으로 시터를 검색하여 적합한 펫시터를 찾을 수 있도록 한다."
        - story_05_1: "펫시터 지망생은 펫시터로 활동하기 위해 필요한 정보를 등록하고 심사를 거쳐 검증된 시터로서 활동할 수 있도록 한다."
-   **제약 Policy**:
    -   POL-17: 시터 검색 시 조건에 맞는 시터 목록을 2초 이내에 표시해야 한다.

### User (ID: ENT-18)
-   **설명**: 서비스 사용자 계정 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | userId | uuid | O | | 사용자 고유 식별자 |
    | email | string | O | email | 사용자 이메일 |
    | socialProvider | enum | O | enum: KAKAO|GOOGLE | 소셜 로그인 제공자 |
    | socialId | string | O | | 소셜 서비스 사용자 ID |
    | role | enum | O | enum: pet_owner|pet_sitter|admin | 사용자 역할 |
    | createdAt | datetime | O | | 가입 시각 (UTC) |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_06_1: "사용자는 서비스에 가입하거나 로그인할 때 카카오 또는 구글 계정을 통해 간편하게 인증하여 빠르고 편리하게 서비스를 이용할 수 있도록 한다."
        - story_06_2: "신규 사용자는 회원가입 시 보호자 또는 시터 역할을 선택하여 자신에게 맞는 서비스 경험을 시작하고, 필요에 따라 역할을 변경하거나 추가할 수 있…"
-   **제약 Policy**:
    -   POL-20: 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다.

### WalkPathPoint (ID: ENT-19)
-   **설명**: 산책 경로를 구성하는 개별 GPS 좌표
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | pointId | uuid | O | | 경로 지점 고유 식별자 |
    | walkId | uuid | O | | 관련 산책 기록 고유 식별자 |
    | latitude | double | O | -90~90 | 위도 |
    | longitude | double | O | -180~180 | 경도 |
    | timestamp | datetime | O | | 기록 시각 (UTC) |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: inferred
    -   `related_stories`:
        - story_04_5: "시터가 '산책 시작' 버튼을 누르면 시스템은 GPS를 통해 산책 경로 기록을 시작해야 한다."
-   **제약 Policy**: (없음)

### WalkRecord (ID: ENT-20)
-   **설명**: 펫의 산책 경로 기록 정보
-   **속성 (Attributes)**:
    | 필드 | 타입 | 필수 | 제약 | 설명 |
    |------|------|------|------|------|
    | walkId | uuid | O | | 산책 기록 고유 식별자 |
    | bookingId | uuid | O | | 관련 돌봄 예약 고유 식별자 |
    | sitterId | uuid | O | | 산책 기록 시터 고유 식별자 |
    | startTime | datetime | O | | 산책 시작 시각 (UTC) |
    | endTime | datetime | O | | 산책 종료 시각 (UTC) |
    | distance | double | - | >=0 | 총 산책 거리 (km) |
    | mapImageUrl | string | - | url | 산책 경로 지도 이미지 URL |
-   **PRD 추적성 (Lineage)**:
    -   `confidence`: direct
    -   `related_stories`:
        - story_04_5: "펫시터는 산책 시작 시 경로 기록을 활성화하고 종료 시 비활성화하여 보호자가 펫의 산책 경로를 지도로 확인하고 투명한 돌봄을 신뢰할 수 있도록…"
-   **제약 Policy**:
    -   POL-13: 산책 경로 기록은 산책 시작·종료 버튼을 눌렀을 때만 활성화되어야 한다.

---

## 3. Policies

-   **POL-01**: Availability — 서비스는 연중무휴 99.9%의 가용성을 보장해야 한다. (적용 대상: 전 시스템)
-   **POL-02**: Compliance — 돌봄 시작 24시간 이내에 보호자가 취소하면 돌봄비의 절반을 환불해야 한다. (적용 대상: Refund)
-   **POL-03**: Compliance — 돌봄 시작 24시간 전까지 보호자가 취소하면 전액을 환불해야 한다. (적용 대상: Refund)
-   **POL-04**: Compliance — 시터가 돌봄을 취소하면 언제든 보호자에게 전액을 환불하고, 같은 날짜에 가능한 다른 시터를 추천해야 한다. (적용 대상: Refund)
-   **POL-05**: Concurrency — 정기 돌봄 결제는 매주 자동으로 등록된 결제 수단으로 이루어져야 한다. (적용 대상: RecurringCareBooking)
-   **POL-06**: DataQuality — 과거 날짜로 일정을 등록하려 하거나, 필수 정보(일정 종류, 날짜)가 누락되면 저장 요청을 거부해야 한다. (적용 대상: CareSchedule)
-   **POL-07**: DataQuality — 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우 중복 등록을 방지해야 한다. (적용 대상: Pet)
-   **POL-08**: DataQuality — 체크인 기록 없이 체크아웃을 시도하면 오류 메시지를 표시하고 체크아웃을 거부해야 한다. (적용 대상: CheckinCheckoutRecord)
-   **POL-09**: DataQuality — 펫 프로필 등록 및 수정 시 모든 필수 정보(이름, 종, 생년월일)가 유효하게 입력되지 않으면 저장 요청을 거부해야 한다. (적용 대상: Pet)
-   **POL-10**: EdgeCase — 네트워크 지연 시 로딩 스피너를 표시해야 한다. (적용 대상: 전 시스템)
-   **POL-11**: EdgeCase — 돌봄 신청 시 결제가 완료되지 않으면 예약이 확정되지 않도록 해야 한다. (적용 대상: CareBooking)
-   **POL-12**: EdgeCase — 분쟁이 접수된 돌봄 건에 대해서는 해당 시터의 정산 지급을 일시적으로 보류해야 한다. (적용 대상: Settlement)
-   **POL-13**: EdgeCase — 산책 경로 기록은 산책 시작·종료 버튼을 눌렀을 때만 활성화되어야 한다. (적용 대상: WalkRecord)
-   **POL-14**: EdgeCase — 시터가 하루(24시간) 이내에 돌봄 신청에 응답이 없을 경우 보호자에게 '다른 시터도 찾아보세요' 알림을 발송해야 한다. (적용 대상: CareBooking)
-   **POL-15**: EdgeCase — 이미지 업로드 실패 시 재시도 옵션을 제공해야 한다. (적용 대상: 전 시스템)
-   **POL-16**: Performance — 모든 API 응답은 2초 이내에 이루어져야 한다 (90th percentile 기준). (적용 대상: 전 시스템)
-   **POL-17**: Performance — 시터 검색 시 조건에 맞는 시터 목록을 2초 이내에 표시해야 한다. (적용 대상: Sitter)
-   **POL-18**: Performance — 펫 프로필 화면에 업데이트된 정보를 1초 이내에 표시해야 한다. (적용 대상: Pet)
-   **POL-19**: Security — 모든 데이터 전송 시 HTTPS를 사용해야 한다. (적용 대상: 전 시스템)
-   **POL-20**: Security — 모든 사용자 개인 정보 및 펫 정보는 암호화되어 저장되어야 한다. (적용 대상: User)

---

## 4. 전 시스템 적용 정책 (요약)

-   POL-01: Availability — 서비스는 연중무휴 99.9%의 가용성을 보장해야 한다.
-   POL-10: EdgeCase — 네트워크 지연 시 로딩 스피너를 표시해야 한다.
-   POL-15: EdgeCase — 이미지 업로드 실패 시 재시도 옵션을 제공해야 한다.
-   POL-16: Performance — 모든 API 응답은 2초 이내에 이루어져야 한다 (90th percentile 기준).
-   POL-19: Security — 모든 데이터 전송 시 HTTPS를 사용해야 한다.

---

## 5. Screens (FE 코드 contract)

### 결제 (ID: SCREEN-01)
-   **경로**: /payment
-   **설명**: 돌봄 신청 후 결제 수단을 선택하고 결제를 진행하는 화면
-   **구현 Story**: Story-09.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-19 | PATCH | /api/v1/sitters/{sitterId}/status |
-   **다음 화면**: (없음 — 종착 화면 또는 미명시)

### 로그인/가입 (ID: SCREEN-02)
-   **경로**: /auth/login
-   **설명**: 소셜 로그인 버튼과 역할 선택 옵션을 제공하는 화면
-   **구현 Story**: Story-06.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-26 | GET | /api/v1/users/{userId}/dashboard/sitter |
    | API-25 | GET | /api/v1/users/{userId}/dashboard/owner |
    | API-34 | POST | /api/v1/recurring-carebookings |
-   **다음 화면**:
    - /owner/dashboard
    - /sitter/dashboard
    - /sitter/registration

### 마이 펫 (ID: SCREEN-03)
-   **경로**: /my-pets
-   **설명**: 등록된 펫 목록을 표시하고 펫 프로필을 등록 및 수정하는 화면
-   **구현 Story**: Story-01.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-30 | GET | /api/v1/sitters/{sitterId}/earnings |
    | API-10 | POST | /api/v1/carebookings/{bookingId}/checkin |
-   **다음 화면**:
    - /my-pets/form

### 보호자 메인 (ID: SCREEN-04)
-   **경로**: /owner/dashboard
-   **설명**: 시터 검색, 진행 중인 돌봄, 추천 시터를 표시하는 보호자용 메인 화면
-   **구현 Story**: Story-08.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-01 | POST | /api/v1/pets |
-   **다음 화면**:
    - /sitter/search
    - /carebookings/{bookingId}/detail
    - /favorite-sitters

### 사전 미팅 예약 (ID: SCREEN-05)
-   **경로**: /carebookings/{bookingId}/premeeting
-   **설명**: 돌봄 신청 완료 후 사전 미팅을 요청하고 예약하는 화면
-   **구현 Story**: Story-07.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-29 | POST | /api/v1/carebookings/{bookingId}/cancel |
    | API-20 | POST | /api/v1/auth/social/google/login |
-   **다음 화면**: (없음 — 종착 화면 또는 미명시)

### 서비스 인트로 (ID: SCREEN-06)
-   **경로**: /intro
-   **설명**: 앱 최초 실행 시 서비스의 핵심 가치를 설명하는 인트로 화면
-   **구현 Story**: Story-13.1
-   **호출 API**: ⚠️ API 호출 없음 — 정적 화면 또는 라우터 placeholder?
-   **다음 화면**:
    - /auth/login

### 시터 검색 (ID: SCREEN-07)
-   **경로**: /sitter/search
-   **설명**: 시터 검색 필터 및 검색 결과를 표시하는 화면
-   **구현 Story**: Story-03.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-04 | GET | /api/v1/sitters |
-   **다음 화면**:
    - /sitter/{sitterId}/profile

### 시터 등록 및 심사 (ID: SCREEN-08)
-   **경로**: /sitter/registration
-   **설명**: 시터 정보 입력 폼과 심사 대기 상태를 표시하는 화면
-   **구현 Story**: Story-05.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-24 | PATCH | /api/v1/premeetings/{meetingId}/status |
    | API-33 | GET | /api/v1/users/{userId}/favorite-sitters |
-   **다음 화면**: (없음 — 종착 화면 또는 미명시)

### 시터 마이페이지 (ID: SCREEN-09)
-   **경로**: /sitter/mypage
-   **설명**: 시터의 수입 및 정산 내역을 표시하는 화면
-   **구현 Story**: Story-09.3
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-03 | POST | /api/v1/careschedules |
-   **다음 화면**: (없음 — 종착 화면 또는 미명시)

### 시터 메인 (ID: SCREEN-10)
-   **경로**: /sitter/dashboard
-   **설명**: 새로운 돌봄 신청, 예정된 돌봄 일정, 미확인 메시지를 표시하는 시터용 메인 화면
-   **구현 Story**: Story-08.2
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-02 | PATCH | /api/v1/pets/{petId} |
-   **다음 화면**:
    - /carebookings/{bookingId}/detail

### 시터 프로필 상세 (ID: SCREEN-11)
-   **경로**: /sitter/{sitterId}/profile
-   **설명**: 시터의 상세 정보, 후기, 돌봄 신청 버튼을 표시하는 화면
-   **구현 Story**: Story-03.2
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-12 | GET | /api/v1/carebookings/{bookingId}/timeline |
    | API-05 | GET | /api/v1/sitters/{sitterId} |
-   **다음 화면**:
    - /carebookings/apply

### 단골 시터 목록 (ID: SCREEN-12)
-   **경로**: /favorite-sitters
-   **설명**: 이전에 돌봄을 받았던 단골 시터 목록을 표시하고 재예약을 신청하는 화면
-   **구현 Story**: Story-12.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-06 | POST | /api/v1/carebookings |
-   **다음 화면**:
    - /carebookings/apply

### 돌봄 신청 (ID: SCREEN-13)
-   **경로**: /carebookings/apply
-   **설명**: 돌봄 유형, 날짜, 시간, 요청사항을 입력하는 폼 화면
-   **구현 Story**: Story-03.3
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-12 | GET | /api/v1/carebookings/{bookingId}/timeline |
-   **다음 화면**:
    - /payment

### 돌봄 상세 (ID: SCREEN-14)
-   **경로**: /carebookings/{bookingId}/detail
-   **설명**: 돌봄 타임라인, 일지 작성, 체크인/아웃, 분쟁 접수 기능 등을 표시하는 화면
-   **구현 Story**: Story-04.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-16 | GET | /api/v1/carebookings/{bookingId}/dailysummary |
    | API-09 | POST | /api/v1/carebookings/{bookingId}/reviews |
    | API-15 | POST | /api/v1/carebookings/{bookingId}/walks/start |
    | API-08 | POST | /api/v1/carebookings/{bookingId}/dailylogs |
    | API-14 | POST | /api/v1/carebookings/{bookingId}/walks/end |
    | API-23 | POST | /api/v1/carebookings/{bookingId}/premeetings |
    | API-13 | GET | /api/v1/carebookings/{bookingId}/walks |
    | API-18 | POST | /api/v1/sitters/registrations |
    | API-22 | PUT | /api/v1/users/{userId}/role |
    | API-17 | PATCH | /api/v1/carebookings/{bookingId}/dailysummary/sendtime |
    | API-07 | PATCH | /api/v1/carebookings/{bookingId}/accept |
-   **다음 화면**: (없음 — 종착 화면 또는 미명시)

### 돌봄 일정 (ID: SCREEN-15)
-   **경로**: /care-schedules
-   **설명**: 등록된 돌봄 일정 목록을 표시하고 일정을 추가하는 화면
-   **구현 Story**: Story-02.1
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-11 | POST | /api/v1/carebookings/{bookingId}/checkout |
-   **다음 화면**:
    - /care-schedules/form

### 정기 돌봄 설정 (ID: SCREEN-16)
-   **경로**: /recurring-carebookings/settings
-   **설명**: 반복 요일, 기간, 시간 설정 및 결제 수단 등록을 위한 화면
-   **구현 Story**: Story-12.2
-   **호출 API**:
    | API ID | Method | Endpoint |
    |--------|--------|----------|
    | API-21 | POST | /api/v1/auth/social/kakao/login |
    | API-32 | PATCH | /api/v1/disputes/{disputeId}/status |
-   **다음 화면**: (없음 — 종착 화면 또는 미명시)

---

## 6. 구현 체크리스트

### POST /api/v1/pets
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### PATCH /api/v1/pets/{petId}
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/careschedules
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/sitters
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/sitters/{sitterId}
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### PATCH /api/v1/carebookings/{bookingId}/accept
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/dailylogs
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/reviews
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/checkin
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/checkout
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/carebookings/{bookingId}/timeline
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/carebookings/{bookingId}/walks
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/walks/end
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/walks/start
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/carebookings/{bookingId}/dailysummary
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### PATCH /api/v1/carebookings/{bookingId}/dailysummary/sendtime
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/sitters/registrations
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### PATCH /api/v1/sitters/{sitterId}/status
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/auth/social/google/login
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/auth/social/kakao/login
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### PUT /api/v1/users/{userId}/role
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/premeetings
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### PATCH /api/v1/premeetings/{meetingId}/status
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/users/{userId}/dashboard/owner
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/users/{userId}/dashboard/sitter
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/payments
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/payments/{paymentId}/settle
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/cancel
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/sitters/{sitterId}/earnings
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/carebookings/{bookingId}/disputes
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### PATCH /api/v1/disputes/{disputeId}/status
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### GET /api/v1/users/{userId}/favorite-sitters
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### POST /api/v1/recurring-carebookings
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트

### PATCH /api/v1/recurring-carebookings/{recurringBookingId}/sessions/{sessionId}/skip
-   [ ] 엔드포인트 정의 및 라우팅
-   [ ] 요청 검증 (Bean Validation 등)
-   [ ] 비즈니스 로직 구현
-   [ ] 영속화 (Repository ↔ DB)
-   [ ] 인증/인가 처리
-   [ ] 에러 응답 매핑 (위 표 기준)
-   [ ] 단위/통합 테스트