package com.petcare.careprogress.dto;

import com.petcare.careprogress.domain.WalkRecord;
import java.time.OffsetDateTime;
import java.util.UUID;

/** POST .../walks/start 응답 (201): {@code {walkId, startTime}}. */
public record WalkStartResponse(UUID walkId, OffsetDateTime startTime) {

    public static WalkStartResponse from(WalkRecord w) {
        return new WalkStartResponse(w.getId(), w.getStartTime());
    }
}
