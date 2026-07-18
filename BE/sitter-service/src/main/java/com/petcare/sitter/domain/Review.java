package com.petcare.sitter.domain;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Review (ENT-15 / DENT-04) — 시터 관리 서비스가 소유한다.
 *
 * <p>소유 서비스 근거: 3_architecture.md SVC-09 owned_aggregates=[Review, Sitter] (CLAUDE.md 규칙 1).
 * <p>Phase 4 에서는 시터 프로필 조회 시 후기 목록을 <b>읽기</b>만 한다. 후기 작성(POST .../reviews)은
 * Story-04.2 로 이후 Phase 의 대상이다.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    private UUID id;
    private UUID careBookingId;
    private UUID sitterId;
    private UUID reviewerId;
    private Integer rating;
    private String comment;
    private OffsetDateTime createdAt;
}
