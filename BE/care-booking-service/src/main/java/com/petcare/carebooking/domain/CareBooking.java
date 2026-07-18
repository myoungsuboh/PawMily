package com.petcare.carebooking.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 돌봄 예약 애그리거트 루트 (ENT-02 / AGG-02).
 *
 * <p>불변식(2_ddd): startDate &lt;= endDate (DB CHECK ck_care_bookings_date_order 백스톱).
 * <p>sitterId 는 sitters.id (FK) 이며 users.id 가 아니다 — 소유권 검사 시 매핑 필요
 * (_workspace/spec-conflicts.md 충돌 Q).
 */
@Getter
@Setter
@Builder
public class CareBooking {

    private UUID id;
    private UUID ownerId;
    private UUID sitterId;
    private UUID petId;
    private CareType careType;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String requests;
    private BookingStatus status;
}
