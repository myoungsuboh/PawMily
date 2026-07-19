package com.petcare.careprogress.dto;

import com.petcare.careprogress.domain.CheckType;
import com.petcare.careprogress.domain.CheckinCheckoutRecord;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * POST .../checkin, .../checkout 응답 (201): {@code {recordId, bookingId, type, timestamp}}.
 */
public record CheckRecordResponse(UUID recordId, UUID bookingId, CheckType type, OffsetDateTime timestamp) {

    public static CheckRecordResponse from(CheckinCheckoutRecord r) {
        return new CheckRecordResponse(r.getId(), r.getCareBookingId(), r.getType(), r.getRecordedAt());
    }
}
