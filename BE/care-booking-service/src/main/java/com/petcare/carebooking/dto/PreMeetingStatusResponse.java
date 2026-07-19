package com.petcare.carebooking.dto;

import com.petcare.carebooking.domain.PreMeeting;
import com.petcare.carebooking.domain.PreMeetingStatus;
import java.util.UUID;

/**
 * PATCH /api/v1/premeetings/{meetingId}/status 응답 (200): {@code {meetingId, status}}.
 */
public record PreMeetingStatusResponse(UUID meetingId, PreMeetingStatus status) {

    public static PreMeetingStatusResponse from(PreMeeting m) {
        return new PreMeetingStatusResponse(m.getId(), m.getStatus());
    }
}
