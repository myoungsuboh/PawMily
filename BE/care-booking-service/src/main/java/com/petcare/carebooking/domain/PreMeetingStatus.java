package com.petcare.carebooking.domain;

/**
 * 사전 미팅 상태 (1_spack.md 채택 — DB CHECK ck_pre_meetings_status 와 일치, 충돌 D 계열).
 *
 * <p>전이: PENDING → ACCEPTED(수락) / CANCELLED(거절·취소). COMPLETED 는 미팅 종료(후속 Phase).
 */
public enum PreMeetingStatus {
    PENDING,
    ACCEPTED,
    COMPLETED,
    CANCELLED
}
