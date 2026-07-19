package com.petcare.careprogress.domain;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 산책 경로 GPS 좌표 (ENT-19 / DENT-08). append-only 고빈도 포인트.
 *
 * <p>lat/lon 은 plain double 컬럼으로 저장한다 — 스펙은 좌표 저장·조회만 요구하고 공간 쿼리
 * (반경검색 등)가 없으며, skills/db/postgis 규칙 5(대량 raw 포인트 테이블엔 GIST 미설치)와도
 * 정합. 거리 계산이 필요한 walk 종료 시에만 이 좌표로 PostGIS geography 를 즉석 구성한다.
 */
@Getter
@Setter
@Builder
public class WalkPathPoint {

    private UUID id;
    private UUID walkRecordId;
    private double latitude;
    private double longitude;
    private OffsetDateTime recordedAt;
}
