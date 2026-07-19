package com.petcare.careprogress.dao;

import com.petcare.careprogress.domain.WalkPathPoint;
import com.petcare.careprogress.domain.WalkRecord;
import com.petcare.careprogress.dto.WalkPathPointDto;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 산책 기록 영속성 (MyBatis). SQL 은 mapper/WalkMapper.xml. */
@Mapper
public interface WalkDao {

    /** 산책 시작 기록 저장(IN_PROGRESS). */
    void insertWalk(WalkRecord walk);

    /** 해당 예약의 진행 중(IN_PROGRESS) 산책 (없으면 null). */
    WalkRecord findInProgressWalk(@Param("bookingId") UUID bookingId);

    /** GPS 좌표 일괄 저장. */
    void insertPathPoints(@Param("points") List<WalkPathPoint> points);

    /**
     * IN_PROGRESS → COMPLETED 전이(CAS) + PostGIS 로 총 거리(미터) 계산해 저장.
     * 반드시 좌표 저장(insertPathPoints) 후 호출한다. 갱신 행 수 반환(0 이면 이미 처리됨).
     */
    int endWalk(
            @Param("walkId") UUID walkId,
            @Param("endTime") OffsetDateTime endTime,
            @Param("updatedBy") UUID updatedBy);

    /** 해당 예약의 가장 최근 산책 (없으면 null). */
    WalkRecord findLatestWalk(@Param("bookingId") UUID bookingId);

    /** 산책의 좌표 목록(시간순) — 조회 응답용(lat/lon 만). */
    List<WalkPathPointDto> findPathPoints(@Param("walkId") UUID walkId);
}
