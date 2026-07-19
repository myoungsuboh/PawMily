package com.petcare.careprogress.domain;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 돌봄일지 (ENT-05 / AGG-05).
 *
 * <p>sitterId·petId 는 돌봄 예약(care_bookings)에서 파생한다 — 시터가 임의 값을 넣지 못하게
 * 요청 본문이 아니라 서버가 예약에서 읽어 채운다. sitterId 는 sitters.id (충돌 Q).
 */
@Getter
@Setter
@Builder
public class DailyLog {

    private UUID id;
    private UUID careBookingId;
    private UUID sitterId;
    private UUID petId;
    private String memo;
    private String imageUrl;
    private OffsetDateTime logTime;
    /** 작성한 '사용자' id (users.id) — 감사 컬럼 created_by. sitterId 와 다르다(충돌 Q). */
    private UUID createdBy;
}
