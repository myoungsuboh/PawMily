package com.petcare.carebooking.domain;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 사전 미팅 (ENT-11 / DENT-03, CareBooking 애그리거트 소속).
 *
 * <p>scheduledTime 은 스펙 필드명(2_ddd meetingDateTime). sitterId 는 sitters.id (충돌 Q).
 */
@Getter
@Setter
@Builder
public class PreMeeting {

    private UUID id;
    private UUID careBookingId;
    private UUID ownerId;
    private UUID sitterId;
    private OffsetDateTime scheduledTime;
    private PreMeetingStatus status;
}
