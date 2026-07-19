package com.petcare.careprogress.domain;

/**
 * 산책 기록 상태 (AGG-06, DB CHECK ck_walk_records_status 와 일치).
 *
 * <p>start 시 IN_PROGRESS, end 시 COMPLETED. 한 예약에 IN_PROGRESS 는 하나만.
 */
public enum WalkStatus {
    IN_PROGRESS,
    COMPLETED
}
