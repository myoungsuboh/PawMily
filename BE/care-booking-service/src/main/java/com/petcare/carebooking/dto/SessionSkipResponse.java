package com.petcare.carebooking.dto;

import com.petcare.carebooking.domain.RecurringCareBookingSession;
import com.petcare.carebooking.domain.SessionStatus;
import java.util.UUID;

/**
 * PATCH .../sessions/{sessionId}/skip 응답 (200): {@code {sessionId, status}}.
 */
public record SessionSkipResponse(UUID sessionId, SessionStatus status) {

    public static SessionSkipResponse from(RecurringCareBookingSession s) {
        return new SessionSkipResponse(s.getId(), s.getStatus());
    }
}
