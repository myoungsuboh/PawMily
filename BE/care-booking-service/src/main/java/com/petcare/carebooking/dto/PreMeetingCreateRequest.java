package com.petcare.carebooking.dto;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

/**
 * POST /api/v1/carebookings/{bookingId}/premeetings 요청 본문.
 *
 * <p>1_spack.md: {@code scheduledTime} (datetime, future_datetime, UTC).
 * <p>미래 시각 검증은 서비스에서 Clock 으로 수행한다.
 */
public record PreMeetingCreateRequest(
        @NotNull(message = "미팅 예정 시각은 필수입니다")
        OffsetDateTime scheduledTime) {
}
