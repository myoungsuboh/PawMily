package com.petcare.carebooking.dto;

import jakarta.validation.constraints.Size;

/**
 * PATCH /api/v1/recurring-carebookings/{recurringBookingId}/sessions/{sessionId}/skip 요청 본문.
 *
 * <p>1_spack.md: {@code skipReason} (string, len&lt;=255, 선택). 본문 자체가 없을 수도 있다.
 */
public record SessionSkipRequest(
        @Size(max = 255, message = "건너뛰기 사유는 255자 이하여야 합니다")
        String skipReason) {
}
