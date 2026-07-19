package com.petcare.carebooking.dao;

import com.petcare.carebooking.domain.RecurringCareBooking;
import com.petcare.carebooking.domain.RecurringCareBookingSession;
import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 정기 돌봄 예약·회차 영속성 (MyBatis). SQL 은 mapper/RecurringCareBookingMapper.xml. */
@Mapper
public interface RecurringCareBookingDao {

    void insertRecurring(RecurringCareBooking recurring);

    /** 반복 요일 3NF 자식 행 일괄 저장. */
    void insertRepeatDays(
            @Param("recurringId") UUID recurringId,
            @Param("days") List<DayOfWeek> days);

    /** 생성된 개별 회차 일괄 저장. */
    void insertSessions(
            @Param("sessions") List<RecurringCareBookingSession> sessions,
            @Param("createdBy") UUID createdBy);

    /** 정기 돌봄의 시터 id(sitters.id) 를 조회 (없으면 null) — 소유권 검사·존재 확인. */
    UUID findSitterIdOfRecurring(@Param("recurringId") UUID recurringId);

    /** 회차 조회 — 반드시 해당 정기 돌봄에 속한 것만 (없으면 null). */
    RecurringCareBookingSession findSession(
            @Param("recurringId") UUID recurringId,
            @Param("sessionId") UUID sessionId);

    /**
     * SCHEDULED → SKIPPED 낙관적 전이 (CAS). sitter_unavailable=true 로 표시.
     * @return 갱신된 행 수(0 이면 이미 처리됨)
     */
    int skipSession(
            @Param("sessionId") UUID sessionId,
            @Param("skipReason") String skipReason,
            @Param("updatedBy") UUID updatedBy);
}
