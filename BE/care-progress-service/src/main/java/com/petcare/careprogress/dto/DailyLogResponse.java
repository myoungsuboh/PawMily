package com.petcare.careprogress.dto;

import com.petcare.careprogress.domain.DailyLog;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * POST .../dailylogs 응답 (201): {@code {logId, bookingId, logTime}}.
 */
public record DailyLogResponse(UUID logId, UUID bookingId, OffsetDateTime logTime) {

    public static DailyLogResponse from(DailyLog log) {
        return new DailyLogResponse(log.getId(), log.getCareBookingId(), log.getLogTime());
    }
}
