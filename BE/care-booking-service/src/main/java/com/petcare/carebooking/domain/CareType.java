package com.petcare.carebooking.domain;

/**
 * 돌봄 유형 (1_spack.md ENT-02).
 *
 * <ul>
 *   <li>{@link #BOARDING} 위탁 돌봄 — 시터가 펫을 맡아 돌봄 (기간 단위)</li>
 *   <li>{@link #VISITING} 방문 돌봄 — 시터가 방문 (시작·종료 시간 필수)</li>
 * </ul>
 */
public enum CareType {
    BOARDING,
    VISITING
}
