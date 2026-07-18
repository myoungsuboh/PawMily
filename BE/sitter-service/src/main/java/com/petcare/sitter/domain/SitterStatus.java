package com.petcare.sitter.domain;

/**
 * 시터 심사 상태.
 *
 * <p>1_spack.md ENT-17 Sitter.status — {@code enum: PENDING|APPROVED|REJECTED}
 * <p>DB CHECK 제약 ck_sitters_status 와 동일 (V1__init_schema.sql).
 * <p>(2_ddd.md 는 PENDING_APPROVAL|APPROVED|REJECTED|INACTIVE 로 적으나 1_spack 채택 — 충돌 D)
 */
public enum SitterStatus {
    PENDING,
    APPROVED,
    REJECTED
}
