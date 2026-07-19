package com.petcare.carebooking.domain;

/**
 * 정기 돌봄 상태 (1_spack.md / 2_ddd AGG-03 불변식 status in {ACTIVE, CANCELLED}).
 *
 * <p>DB CHECK ck_recurring_status: ACTIVE|PAUSED|CANCELLED. 생성 시 ACTIVE.
 */
public enum RecurringStatus {
    ACTIVE,
    PAUSED,
    CANCELLED
}
