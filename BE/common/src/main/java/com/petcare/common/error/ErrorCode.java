package com.petcare.common.error;

import org.springframework.http.HttpStatus;

/**
 * 스펙에 정의된 에러 코드.
 *
 * <p>모든 값은 {@code 1_spack.md} 각 API 의 "에러 응답 (Error cases)" 표에서 그대로 가져온 것이다.
 * 코드·메시지·HTTP 상태를 임의로 만들지 않는다 (CLAUDE.md 규칙 3: 요구사항을 지어내지 말 것).
 */
public enum ErrorCode {

    // ── 공통 ──
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력값입니다"),
    AUTH_REQUIRED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다"),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "요청을 처리할 수 없습니다"),

    // ── 인증 (POST /auth/social/{google,kakao}/login) ──
    INVALID_TOKEN(HttpStatus.BAD_REQUEST, "유효하지 않은 인증 토큰입니다"),
    SOCIAL_SERVICE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "소셜 로그인에 실패했습니다"),

    // ── 사용자 (PUT /users/{userId}/role, GET /users/{userId}/dashboard/*) ──
    INVALID_ROLE(HttpStatus.BAD_REQUEST, "유효하지 않은 역할입니다"),
    FORBIDDEN_OWNER(HttpStatus.FORBIDDEN, "권한이 없습니다"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다"),

    // ── 펫 (POST /pets, PATCH /pets/{petId}) ──
    // POL-07: 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우
    DUPLICATE_PET(HttpStatus.CONFLICT, "이미 등록된 펫입니다"),
    PET_NOT_FOUND(HttpStatus.NOT_FOUND, "펫을 찾을 수 없습니다"),

    // ── 시터 (GET /sitters, GET /sitters/{sitterId}) ──
    // GET /sitters 검증 실패는 code=INVALID_INPUT 을 쓰되 메시지만 "잘못된 검색 조건입니다"
    // (1_spack.md — 같은 code, 엔드포인트별 메시지). BusinessException 의 메시지 오버라이드로 처리.
    SITTER_NOT_FOUND(HttpStatus.NOT_FOUND, "시터를 찾을 수 없습니다"),

    // ── 시터 등록/심사 (POST /sitters/registrations, PATCH /sitters/{id}/status) ──
    ALREADY_REGISTERED(HttpStatus.CONFLICT, "이미 시터로 등록되었거나 심사 중입니다"),
    INVALID_STATUS_TRANSITION(HttpStatus.BAD_REQUEST, "유효하지 않은 상태 변경입니다"),
    // 운영팀(admin) 권한 없음 — status 변경 전용
    FORBIDDEN_ROLE(HttpStatus.FORBIDDEN, "권한이 없습니다"),

    // ── 돌봄 예약 (POST /carebookings, PATCH .../accept, GET .../timeline) ──
    // 선택한 날짜/시간에 시터가 돌봄 불가능
    SITTER_UNAVAILABLE(HttpStatus.CONFLICT, "시터가 해당 시간에 돌봄이 불가능합니다"),
    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND, "돌봄을 찾을 수 없습니다"),
    // accept 시 예약 상태가 PENDING 이 아님 (이미 수락/거절/취소됨)
    // code 이름은 1_spack.md PATCH accept 에러표의 wire code "INVALID_STATUS" 와 정확히 일치해야 한다
    INVALID_STATUS(HttpStatus.BAD_REQUEST, "이미 처리된 돌봄 신청입니다"),
    // 해당 돌봄의 시터/보호자가 아님 (accept·timeline 소유권 검사)
    FORBIDDEN_ACCESS(HttpStatus.FORBIDDEN, "권한이 없습니다"),

    // ── 사전 미팅 (POST .../premeetings, PATCH /premeetings/{id}/status) ──
    // 유효하지 않은 미팅 시간 또는 이미 돌봄이 확정된 경우
    INVALID_MEETING_TIME(HttpStatus.BAD_REQUEST, "유효하지 않은 미팅 시간입니다"),
    MEETING_NOT_FOUND(HttpStatus.NOT_FOUND, "사전 미팅을 찾을 수 없습니다"),

    // ── 정기 돌봄 (POST /recurring-carebookings, PATCH .../sessions/{id}/skip) ──
    // 반복 요일·시작일·종료일 등 일정 정보가 유효하지 않음
    INVALID_SCHEDULE(HttpStatus.BAD_REQUEST, "유효하지 않은 정기 돌봄 일정입니다"),
    // 이미 시작되었거나 취소된 회차를 건너뛰려 함
    INVALID_SESSION_STATUS(HttpStatus.BAD_REQUEST, "이미 처리되었거나 유효하지 않은 회차입니다"),
    BOOKING_OR_SESSION_NOT_FOUND(HttpStatus.NOT_FOUND, "정기 돌봄 또는 회차를 찾을 수 없습니다"),

    // ── 체크인/체크아웃 (POST .../checkin, .../checkout) ──
    ALREADY_CHECKED_IN(HttpStatus.BAD_REQUEST, "이미 체크인되었습니다"),
    // POL-08: 체크인 기록 없이 체크아웃 시도
    NO_CHECKIN_RECORD(HttpStatus.BAD_REQUEST, "체크인 기록이 없습니다"),
    ALREADY_CHECKED_OUT(HttpStatus.CONFLICT, "이미 체크아웃되었습니다"),

    // ── 산책 기록 (POST .../walks/start, .../walks/end, GET .../walks) ──
    ALREADY_STARTED(HttpStatus.BAD_REQUEST, "이미 산책 기록이 시작되었습니다"),
    WALK_NOT_FOUND(HttpStatus.NOT_FOUND, "진행 중인 산책 기록을 찾을 수 없습니다");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }
}
