package com.petcare.carebooking.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;

/**
 * 돌봄 타임라인 이벤트 (GET /carebookings/{id}/timeline).
 *
 * <p>1_spack.md 예시:
 * <pre>
 * {"type":"CHECKIN","timestamp":"2024-07-20T09:00:00Z"}
 * {"type":"DAILY_LOG","timestamp":"...","memo":"산책 완료","imageUrl":"http://..."}
 * {"type":"CHECKOUT","timestamp":"..."}
 * </pre>
 *
 * <p>CHECKIN/CHECKOUT 은 checkin_checkout_records, DAILY_LOG 는 daily_logs 에서 온다.
 * memo·imageUrl 은 DAILY_LOG 에만 존재하므로 null 이면 응답에서 생략한다.
 * (해당 원천 테이블은 Phase 8/9 에서 채워지며, 그 전까지 타임라인은 빈 배열)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TimelineEvent(String type, OffsetDateTime timestamp, String memo, String imageUrl) {
}
