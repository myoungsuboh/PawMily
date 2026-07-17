package com.petcare.pet.dao;

import com.petcare.pet.dto.OwnerDashboardResponse;
import com.petcare.pet.dto.SitterDashboardResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 대시보드 조회 — 여러 애그리게이트에 걸친 <b>읽기 전용</b> 조회.
 *
 * <p>⚠️ 이 DAO 는 펫 관리 서비스가 소유하지 않은 테이블(care_bookings, sitters, care_schedules,
 * notifications)을 읽는다. 근거는 _workspace/spec-conflicts.md 충돌 J:
 * <ul>
 *   <li>두 대시보드 API 의 담당 서비스는 1_spack·3_architecture 가 <b>일치</b>해서 펫 관리 서비스다
 *       (셔플 흔적이 없는 항목이므로 문서를 그대로 따른다)
 *   <li>그런데 3_architecture §4 상 펫 관리 서비스의 outgoing 은 주 DB·캐시뿐 —
 *       다른 서비스로의 호출 경로가 설계에 없다
 *   <li>9개 서비스가 DB-01 을 공유하므로 직접 조회가 설계가 제공하는 유일한 경로다
 * </ul>
 * <b>읽기만 한다</b> — 각 애그리게이트의 쓰기 권한은 소유 서비스에 그대로 남는다.
 *
 * <p>SQL 은 resources/mapper/DashboardMapper.xml
 */
@Mapper
public interface DashboardDao {

    // ── 보호자 대시보드 (story_08_1) ──

    /** 검색 필터 기본값용 — 보호자가 가진 펫의 대표 종. */
    Optional<String> findPrimaryPetSpecies(@Param("ownerId") UUID ownerId);

    /** 진행 중인 돌봄 (status=ACCEPTED 이고 오늘이 기간 안). 없으면 empty. */
    Optional<OwnerDashboardResponse.OngoingCare> findOngoingCare(@Param("ownerId") UUID ownerId);

    /** 추천 시터 — 승인된 시터를 평점 높은 순으로. */
    List<OwnerDashboardResponse.RecommendedSitter> findRecommendedSitters(@Param("limit") int limit);

    // ── 시터 대시보드 (story_08_2) ──

    /** 새로 들어온 돌봄 신청 (status=PENDING), 최신순. */
    List<SitterDashboardResponse.CareBookingSummary> findNewBookings(
            @Param("sitterUserId") UUID sitterUserId, @Param("limit") int limit);

    /** 예정된 돌봄 일정 (오늘 이후), 최신순. */
    List<SitterDashboardResponse.CareScheduleSummary> findUpcomingSchedules(
            @Param("sitterUserId") UUID sitterUserId, @Param("limit") int limit);

    /**
     * 미확인 메시지 — notifications 의 is_read=false 행 (충돌 I).
     * Phase 12 이전에는 알림이 없으므로 빈 목록이 나온다 (목이 아니라 정직한 빈 결과).
     */
    List<SitterDashboardResponse.MessageSummary> findUnreadMessages(
            @Param("userId") UUID userId, @Param("limit") int limit);
}
