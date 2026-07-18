package com.petcare.carebooking.dto;

import com.petcare.carebooking.domain.BookingStatus;
import com.petcare.carebooking.domain.CareBooking;
import com.petcare.carebooking.domain.CareType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * POST /api/v1/carebookings 요청 본문 (1_spack.md 표 그대로).
 *
 * <pre>
 * | ownerId   | uuid   | O | | 펫 보호자 |
 * | sitterId  | uuid   | O | | 펫시터 |
 * | petId     | uuid   | O | | 펫 |
 * | careType  | enum   | O | BOARDING|VISITING |
 * | startDate | date   | O | YYYY-MM-DD |
 * | endDate   | date   | O | YYYY-MM-DD |
 * | startTime | string | - | HH:MM (방문 돌봄 시 필수) |
 * | endTime   | string | - | HH:MM (방문 돌봄 시 필수) |
 * | requests  | string | - | len<=500 |
 * </pre>
 *
 * <p>VISITING 시간 필수·start&lt;=end 등 교차 검증은 서비스에서 수행한다.
 * <p>skills/backEnd/validation-validation-bean.md 규칙 4: 단일 필드 제약은 선언적으로.
 */
public record CareBookingCreateRequest(
        @NotNull(message = "ownerId 는 필수입니다")
        UUID ownerId,

        @NotNull(message = "sitterId 는 필수입니다")
        UUID sitterId,

        @NotNull(message = "petId 는 필수입니다")
        UUID petId,

        @NotNull(message = "돌봄 유형은 필수입니다")
        CareType careType,

        @NotNull(message = "돌봄 시작 날짜는 필수입니다")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate startDate,

        @NotNull(message = "돌봄 종료 날짜는 필수입니다")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate endDate,

        @DateTimeFormat(pattern = "HH:mm")
        LocalTime startTime,

        @DateTimeFormat(pattern = "HH:mm")
        LocalTime endTime,

        @Size(max = 500, message = "요청사항은 500자 이하여야 합니다")
        String requests) {

    /** 방문 돌봄(VISITING)은 시작·종료 시간이 모두 있어야 한다. */
    public boolean isVisitingWithoutTime() {
        return careType == CareType.VISITING && (startTime == null || endTime == null);
    }

    /** 신규 예약 도메인 모델. 상태는 항상 PENDING 으로 시작(POL/AGG-02). */
    public CareBooking toDomain() {
        return CareBooking.builder()
                .ownerId(ownerId)
                .sitterId(sitterId)
                .petId(petId)
                .careType(careType)
                .startDate(startDate)
                .endDate(endDate)
                .startTime(startTime)
                .endTime(endTime)
                .requests(requests)
                .status(BookingStatus.PENDING)
                .build();
    }
}
