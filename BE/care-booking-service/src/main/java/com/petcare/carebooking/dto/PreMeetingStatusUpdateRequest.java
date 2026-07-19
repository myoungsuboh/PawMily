package com.petcare.carebooking.dto;

import com.petcare.carebooking.domain.PreMeetingStatus;
import jakarta.validation.constraints.NotNull;

/**
 * PATCH /api/v1/premeetings/{meetingId}/status 요청 본문.
 *
 * <p>1_spack.md: {@code status} enum ACCEPTED|CANCELLED (수락 또는 거절/취소).
 * 그 외 값은 서비스에서 INVALID_STATUS_TRANSITION 으로 거절한다.
 */
public record PreMeetingStatusUpdateRequest(
        @NotNull(message = "변경할 상태는 필수입니다")
        PreMeetingStatus status) {

    /** 요청으로 허용되는 목표 상태인가 (ACCEPTED 또는 CANCELLED 만). */
    public boolean isAllowedTarget() {
        return status == PreMeetingStatus.ACCEPTED || status == PreMeetingStatus.CANCELLED;
    }
}
