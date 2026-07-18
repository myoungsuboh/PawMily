package com.petcare.careschedule.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * CareSchedule 애그리거트 루트 (ENT-03 / AGG-04).
 *
 * <p>도메인 규칙 (2_ddd.md AGG-04):
 * <ul>
 *   <li>{@code scheduleDate >= now (신규 등록 시)} — POL-06. 서비스에서 Clock 으로 검증
 *   <li>{@code type in {VACCINATION, WALK, FEEDING, ...}} — {@link ScheduleType} + DB CHECK
 * </ul>
 *
 * <p>테이블 care_schedules. 스펙 필드 date/time 은 예약어 회피로 scheduled_date/scheduled_time 컬럼.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareSchedule {

    private UUID id;
    private UUID petId;
    private UUID userId;
    private ScheduleType type;
    private LocalDate scheduledDate;
    private LocalTime scheduledTime;
    private Boolean notificationEnabled;
    private Boolean isRecurring;
    private LocalDate repeatEndDate;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime deletedAt;
    private UUID createdBy;
    private UUID updatedBy;
    private UUID deletedBy;
}
