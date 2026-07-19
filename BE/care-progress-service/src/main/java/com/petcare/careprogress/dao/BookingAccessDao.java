package com.petcare.careprogress.dao;

import com.petcare.careprogress.domain.BookingRef;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 돌봄 진행 서비스가 소유하지 않는 예약/시터를 읽기 위한 공용 접근 DAO (충돌 J).
 *
 * <p>일지·체크인/아웃·산책 서비스가 공통으로 쓰는 소유권 검사 조회를 한곳에 모은다.
 */
@Mapper
public interface BookingAccessDao {

    /** 돌봄 예약의 보호자·시터·펫 참조 조회 (없으면 null) — 404·소유권·파생값용. */
    BookingRef findBookingRef(@Param("bookingId") UUID bookingId);

    /**
     * 요청 주체(userId)에 연결된 활성 시터의 id (없으면 null) — 소유권 검사 시
     * booking.sitterId(=sitters.id) 와 비교하기 위해 필요 (충돌 Q).
     */
    UUID findSitterIdByUserId(@Param("userId") UUID userId);
}
