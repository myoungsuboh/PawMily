package com.petcare.careprogress.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 산책 경로 기록 (ENT-20 / AGG-06).
 *
 * <p>불변식(2_ddd): startTime &lt;= endTime, pathPoints is not empty if status COMPLETED.
 * distance(미터)는 종료 시 PostGIS ST_Length(geography)로 계산해 채운다.
 *
 * <p>@NoArgsConstructor: MyBatis 가 SELECT 컬럼 수와 무관하게 프로퍼티 setter 로 매핑하도록
 * 무인자 생성자를 제공한다(조회 시 created_by 등 일부 컬럼을 생략하므로 생성자 자동매핑은 위험).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalkRecord {

    private UUID id;
    private UUID careBookingId;
    private UUID sitterId;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
    private BigDecimal distance;
    private String mapImageUrl;
    private WalkStatus status;
    private UUID createdBy;
}
