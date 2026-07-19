package com.petcare.careprogress.dao;

import com.petcare.careprogress.domain.BookingRef;
import com.petcare.careprogress.domain.DailyLog;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 돌봄일지 영속성 (MyBatis). SQL 은 mapper/DailyLogMapper.xml. */
@Mapper
public interface DailyLogDao {

    /** 돌봄 예약의 시터·펫 참조 조회 (없으면 null) — 404·소유권·파생값용. */
    BookingRef findBookingRef(@Param("bookingId") UUID bookingId);

    /**
     * 요청 주체(userId)에 연결된 활성 시터의 id (없으면 null) — 소유권 검사 시
     * booking.sitterId(=sitters.id) 와 비교하기 위해 필요 (충돌 Q).
     */
    UUID findSitterIdByUserId(@Param("userId") UUID userId);

    /** 돌봄일지 저장. */
    void insert(DailyLog log);
}
