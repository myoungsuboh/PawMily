package com.petcare.carebooking.dto;

import java.util.List;

/**
 * GET /api/v1/carebookings/{bookingId}/timeline 응답 (200).
 *
 * <p>1_spack.md 응답 본문 표: {@code timelineEvents | array | item: TimelineEvent}.
 */
public record TimelineResponse(List<TimelineEvent> timelineEvents) {
}
