package com.petcare.carebooking.domain;

/**
 * 정기 돌봄 개별 회차 상태 (1_spack.md skip API — DB CHECK ck_sessions_status 와 일치).
 *
 * <p>전이: SCHEDULED → SKIPPED(건너뜀) / COMPLETED / CANCELLED. skip 은 SCHEDULED 에서만 가능.
 */
public enum SessionStatus {
    SCHEDULED,
    SKIPPED,
    COMPLETED,
    CANCELLED
}
