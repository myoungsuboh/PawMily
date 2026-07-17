package com.petcare.pet.service;

import com.petcare.pet.dao.DashboardDao;
import com.petcare.pet.dto.OwnerDashboardResponse;
import com.petcare.pet.dto.SitterDashboardResponse;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 대시보드 조회 (story_08_1 보호자 메인 / story_08_2 시터 메인).
 *
 * <p>여러 애그리게이트를 횡단하는 읽기 전용 조회다 — 근거는 spec-conflicts.md 충돌 J.
 * <p>skills/backEnd/pagination-pagination-filtering.md 규칙 5: limit 최대값을 코드로 강제.
 */
@Service
public class DashboardService {

    /**
     * 목록 상한 — 규칙 5: "클라이언트가 무제한 요청하지 못하게 한다".
     * 대시보드는 요약 화면이라 클라이언트가 개수를 정하지 않고 서버가 고정한다.
     */
    private static final int RECOMMENDED_SITTERS_LIMIT = 10;
    private static final int NEW_BOOKINGS_LIMIT = 20;
    private static final int UPCOMING_SCHEDULES_LIMIT = 20;
    private static final int UNREAD_MESSAGES_LIMIT = 20;

    private final DashboardDao dashboardDao;
    private final Clock clock;

    public DashboardService(DashboardDao dashboardDao, Clock clock) {
        this.dashboardDao = dashboardDao;
        this.clock = clock;
    }

    /** GET /api/v1/users/{userId}/dashboard/owner */
    @Transactional(readOnly = true)
    public OwnerDashboardResponse ownerDashboard(UUID ownerId) {
        // 검색 필터 기본값: 오늘 + 보유 펫의 종.
        // region 은 User 에 지역 필드가 없어 채울 수 없다 — 화면에서 사용자가 직접 고른다.
        var sitterSearch = new OwnerDashboardResponse.SitterSearch(
                null,
                LocalDate.now(clock),
                dashboardDao.findPrimaryPetSpecies(ownerId).orElse(null));

        return new OwnerDashboardResponse(
                sitterSearch,
                // 스펙상 선택 필드 — 진행 중인 돌봄이 없으면 null (JSON 에서 생략됨)
                dashboardDao.findOngoingCare(ownerId).orElse(null),
                dashboardDao.findRecommendedSitters(RECOMMENDED_SITTERS_LIMIT));
    }

    /** GET /api/v1/users/{userId}/dashboard/sitter */
    @Transactional(readOnly = true)
    public SitterDashboardResponse sitterDashboard(UUID sitterUserId) {
        return new SitterDashboardResponse(
                dashboardDao.findNewBookings(sitterUserId, NEW_BOOKINGS_LIMIT),
                dashboardDao.findUpcomingSchedules(sitterUserId, UPCOMING_SCHEDULES_LIMIT),
                // 충돌 I: notifications 의 미읽음 행. Phase 12 이전에는 빈 목록.
                dashboardDao.findUnreadMessages(sitterUserId, UNREAD_MESSAGES_LIMIT));
    }
}
