package com.petcare.careprogress.domain;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 체크인/체크아웃 기록 (ENT-04 / DENT-06).
 *
 * <p>recordedAt 은 스펙 필드명 timestamp. dailyLogId 는 Phase 8 일지와의 연결용(선택) — 미사용.
 */
@Getter
@Setter
@Builder
public class CheckinCheckoutRecord {

    private UUID id;
    private UUID careBookingId;
    private UUID sitterId;
    private CheckType type;
    private OffsetDateTime recordedAt;
    /** 작성한 '사용자' id (users.id) — 감사 컬럼 created_by (충돌 Q: sitterId 와 다름). */
    private UUID createdBy;
}
