package com.petcare.carebooking.domain;

/**
 * 돌봄 예약 상태 (1_spack.md 채택 — _workspace/spec-conflicts.md 충돌 D).
 *
 * <p>상태 전이(2_ddd AGG-02): PENDING → ACCEPTED/REJECTED/CANCELLED,
 * ACCEPTED → COMPLETED/CANCELLED/DISPUTED. 이번 Phase 6 은 PENDING·ACCEPTED 만 다룬다.
 */
public enum BookingStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    COMPLETED,
    CANCELLED,
    DISPUTED
}
