package com.petcare.careschedule.dto;

import com.petcare.careschedule.domain.CareSchedule;
import com.petcare.careschedule.domain.ScheduleType;
import java.time.LocalDate;
import java.util.UUID;

/**
 * POST /api/v1/careschedules 응답 (201).
 *
 * <p>1_spack.md: {@code {scheduleId, type, date}}
 */
public record CareScheduleResponse(UUID scheduleId, ScheduleType type, LocalDate date) {

    public static CareScheduleResponse from(CareSchedule s) {
        return new CareScheduleResponse(s.getId(), s.getType(), s.getScheduledDate());
    }
}
