package com.petcare.carebooking.dto;

import com.petcare.carebooking.domain.CareType;
import com.petcare.carebooking.domain.RecurringCareBooking;
import com.petcare.carebooking.domain.RecurringStatus;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * POST /api/v1/recurring-carebookings 요청 본문 (1_spack.md 표 그대로).
 *
 * <pre>
 * ownerId, sitterId, petId, careType(BOARDING|VISITING), repeatDays[MONDAY..SUNDAY],
 * startTime(HH:MM), endTime(HH:MM), startDate, endDate?, paymentMethodId
 * </pre>
 *
 * <p>repeatDays 비어있지 않음/시간·날짜 순서 등 교차 검증은 서비스에서 (INVALID_SCHEDULE).
 */
public record RecurringCreateRequest(
        @NotNull(message = "ownerId 는 필수입니다")
        UUID ownerId,

        @NotNull(message = "sitterId 는 필수입니다")
        UUID sitterId,

        @NotNull(message = "petId 는 필수입니다")
        UUID petId,

        @NotNull(message = "돌봄 유형은 필수입니다")
        CareType careType,

        // 비어있음/null 은 서비스에서 INVALID_SCHEDULE 로 처리 (스펙 400 코드 일치). 여기서 막지 않음.
        List<DayOfWeek> repeatDays,

        @NotNull(message = "시작 시간은 필수입니다")
        @DateTimeFormat(pattern = "HH:mm")
        LocalTime startTime,

        @NotNull(message = "종료 시간은 필수입니다")
        @DateTimeFormat(pattern = "HH:mm")
        LocalTime endTime,

        @NotNull(message = "시작일은 필수입니다")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate startDate,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate endDate,

        @NotNull(message = "결제 수단은 필수입니다")
        String paymentMethodId) {

    /** 신규 정기 돌봄 도메인 모델. 상태는 ACTIVE 로 시작. repeatDays 는 중복 제거. */
    public RecurringCareBooking toDomain() {
        return RecurringCareBooking.builder()
                .ownerId(ownerId)
                .sitterId(sitterId)
                .petId(petId)
                .careType(careType)
                .repeatDays(repeatDays == null ? List.of() : repeatDays.stream().distinct().toList())
                .startTime(startTime)
                .endTime(endTime)
                .startDate(startDate)
                .endDate(endDate)
                .paymentMethodId(paymentMethodId)
                .status(RecurringStatus.ACTIVE)
                .build();
    }
}
