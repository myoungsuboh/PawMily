package com.petcare.carebooking.dto;

import com.petcare.carebooking.domain.PreMeeting;
import com.petcare.carebooking.domain.PreMeetingStatus;
import java.util.UUID;

/**
 * POST .../premeetings 응답 (201): {@code {meetingId, bookingId, status}}.
 */
public record PreMeetingResponse(UUID meetingId, UUID bookingId, PreMeetingStatus status) {

    public static PreMeetingResponse from(PreMeeting m) {
        return new PreMeetingResponse(m.getId(), m.getCareBookingId(), m.getStatus());
    }
}
