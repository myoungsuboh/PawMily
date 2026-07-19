package com.petcare.careprogress.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * GET .../walks 응답 (200): {@code {walkId, startTime, endTime, pathPoints[]}}.
 *
 * <p>한 예약의 가장 최근 산책을 반환한다. 산책 기록이 없으면 walkId=null, pathPoints=[] 로 준다
 * (스펙에 '산책 없음' 에러가 없어 200 빈 응답으로 처리 — _workspace/spec-conflicts.md 충돌 U).
 */
public record WalkResponse(
        UUID walkId,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        List<WalkPathPointDto> pathPoints) {

    /** 산책 기록이 없을 때. */
    public static WalkResponse empty() {
        return new WalkResponse(null, null, null, List.of());
    }
}
