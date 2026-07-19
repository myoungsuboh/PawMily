package com.petcare.carebooking.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 정기 돌봄 예약 애그리거트 루트 (ENT-12 / AGG-03).
 *
 * <p>불변식(2_ddd): repeatDays is not empty, status in {ACTIVE, CANCELLED}.
 * <p>repeatDays 는 java.time.DayOfWeek (MONDAY..SUNDAY, 스펙 enum 과 이름 일치).
 */
@Getter
@Setter
@Builder
public class RecurringCareBooking {

    private UUID id;
    private UUID ownerId;
    private UUID sitterId;
    private UUID petId;
    private CareType careType;
    private List<DayOfWeek> repeatDays;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDate startDate;
    private LocalDate endDate;
    private String paymentMethodId;
    private RecurringStatus status;
}
