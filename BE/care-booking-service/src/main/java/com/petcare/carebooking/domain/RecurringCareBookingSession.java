package com.petcare.carebooking.domain;

import java.time.LocalDate;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 정기 돌봄 개별 회차 (ENT-13 / DENT-05, RecurringCareBooking 애그리거트 소속).
 *
 * <p>정기 돌봄 생성 시 반복 요일마다 한 건씩 미리 생성된다(SCHEDULED). 시터가 특정 회차를
 * 건너뛰면 SKIPPED + sitterUnavailable=true.
 */
@Getter
@Setter
@Builder
public class RecurringCareBookingSession {

    private UUID id;
    private UUID recurringCareBookingId;
    private LocalDate scheduledDate;
    private UUID sitterId;
    private SessionStatus status;
    private String skipReason;
    private boolean sitterUnavailable;
}
