package com.petcare.carebooking.dao;

import com.petcare.carebooking.domain.CareBooking;
import com.petcare.carebooking.dto.TimelineEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 돌봄 예약 영속성 (MyBatis). SQL 은 mapper/CareBookingMapper.xml.
 *
 * <p>3_architecture.md: 서비스 간 직접 호출 경로가 없으므로 시터/펫 존재·가용성은
 * 공유 DB(DB-01)를 직접 조회한다 (_workspace/spec-conflicts.md 충돌 J 패턴).
 */
@Mapper
public interface CareBookingDao {

    /** sitterId 로 활성 시터가 존재하는지 (404 SITTER_NOT_FOUND 판정). */
    boolean sitterExists(@Param("sitterId") UUID sitterId);

    /**
     * 요청 구간에 시터가 돌봄 가능한지 (409 SITTER_UNAVAILABLE 판정).
     * (1) 구간의 모든 날짜가 sitter_available_dates 에 있고
     * (2) 구간이 겹치는 ACCEPTED 예약이 없어야 true.
     */
    boolean isSitterAvailable(
            @Param("sitterId") UUID sitterId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /** 예약 저장. */
    void insert(CareBooking booking);

    /** 단건 조회 (없으면 null) — 소유권·상태 검사용. */
    CareBooking findById(@Param("id") UUID id);

    /**
     * 요청 주체(userId)에 연결된 활성 시터의 id 를 조회 (없으면 null).
     * accept 소유권 검사 시 booking.sitterId(=sitters.id) 와 비교하기 위해 필요
     * (_workspace/spec-conflicts.md 충돌 Q — 스펙의 sitterId==userId 는 데이터 모델상 성립 불가).
     */
    UUID findSitterIdByUserId(@Param("userId") UUID userId);

    /**
     * 시터 단위 트랜잭션 자문 잠금(pg_advisory_xact_lock). 같은 시터에 대한 동시 accept 를
     * 직렬화해 이중 예약 경합(TOCTOU)을 막는다. 트랜잭션 커밋/롤백 시 자동 해제.
     * (_workspace/spec-conflicts.md 충돌 R — 이중 예약 방지)
     *
     * @return 상수 1 (잠금 획득은 부수효과; 반환값은 사용하지 않는다)
     */
    int lockSitter(@Param("sitterId") UUID sitterId);

    /**
     * 해당 시터에게 요청 구간과 겹치는 <b>확정(ACCEPTED)</b> 예약이 자기 자신(excludeId) 외에
     * 존재하는지. accept 시점 재검사용 — apply 시점 검사만으로는 두 건이 모두 PENDING 인 동안
     * 통과해 둘 다 수락될 수 있으므로(충돌 R) 확정 직전에 다시 본다.
     */
    boolean existsOverlappingAccepted(
            @Param("sitterId") UUID sitterId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("excludeId") UUID excludeId);

    /**
     * PENDING → ACCEPTED 낙관적 상태 전이 (CAS). status='PENDING' 조건으로만 갱신하여
     * 동시 수락 경합(TOCTOU)을 막는다. 갱신된 행 수를 반환(0 이면 이미 처리됨).
     */
    int accept(@Param("id") UUID id, @Param("updatedBy") UUID updatedBy);

    /**
     * 타임라인 이벤트 조회 — checkin_checkout_records + daily_logs 를 시간순 병합.
     * (원천 테이블은 Phase 8/9 에서 채워짐; 그 전까지 빈 리스트)
     */
    List<TimelineEvent> findTimeline(@Param("bookingId") UUID bookingId);
}
