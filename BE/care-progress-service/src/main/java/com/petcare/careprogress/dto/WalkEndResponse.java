package com.petcare.careprogress.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.petcare.careprogress.domain.WalkRecord;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * POST .../walks/end 응답 (200): {@code {walkId, endTime, mapImageUrl?}}.
 *
 * <p>mapImageUrl 은 경로 이미지 생성 기능이 설계에 없어 현재 항상 null(생략) — 충돌 P 계열.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WalkEndResponse(UUID walkId, OffsetDateTime endTime, String mapImageUrl) {

    public static WalkEndResponse from(WalkRecord w) {
        return new WalkEndResponse(w.getId(), w.getEndTime(), w.getMapImageUrl());
    }
}
