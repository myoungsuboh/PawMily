package com.petcare.careprogress.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

/**
 * 산책 경로 좌표 (WalkPathPoint). walks/end 요청·walks 조회 응답 공용.
 *
 * <p>1_spack.md: {@code {latitude, longitude, timestamp?}}. timestamp 는 walks/end 요청에만
 * 나타나며 없으면 서버가 종료 시각으로 채운다. 조회 응답에는 latitude/longitude 만 쓴다
 * (timestamp null 이면 응답에서 생략).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WalkPathPointDto(
        // 범위 검증으로 잘못된 좌표를 400 으로 거른다 — 없으면 PostGIS/DB CHECK 에서 500 이 난다.
        @NotNull(message = "latitude 는 필수입니다")
        @DecimalMin(value = "-90", message = "latitude 는 -90~90 이어야 합니다")
        @DecimalMax(value = "90", message = "latitude 는 -90~90 이어야 합니다")
        Double latitude,

        @NotNull(message = "longitude 는 필수입니다")
        @DecimalMin(value = "-180", message = "longitude 는 -180~180 이어야 합니다")
        @DecimalMax(value = "180", message = "longitude 는 -180~180 이어야 합니다")
        Double longitude,

        OffsetDateTime timestamp) {

    /** 조회 응답용 — 좌표만 담는다. */
    public static WalkPathPointDto coords(double latitude, double longitude) {
        return new WalkPathPointDto(latitude, longitude, null);
    }
}
