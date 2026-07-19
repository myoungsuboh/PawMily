package com.petcare.carebooking.service;

import com.petcare.carebooking.dao.CareBookingDao;
import com.petcare.carebooking.dao.RecurringCareBookingDao;
import com.petcare.carebooking.domain.RecurringCareBooking;
import com.petcare.carebooking.domain.RecurringCareBookingSession;
import com.petcare.carebooking.domain.SessionStatus;
import com.petcare.carebooking.dto.RecurringCreateRequest;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.time.DayOfWeek;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 정기 돌봄 서비스 — 신청(보호자) · 회차 건너뛰기(시터).
 *
 * <p>신청 시 반복 요일마다 개별 회차(SCHEDULED)를 미리 생성한다. 생성 범위는 종료일 유무와
 * 무관하게 최대 {@link #OPEN_ENDED_HORIZON_DAYS}일로 상한을 둔다(스펙에 무한/장기 정기의 생성
 * 범위가 없어 유한 지평으로 제한 — _workspace/spec-conflicts.md 충돌 T). 이후 연장 생성은
 * 주간 자동 결제 스케줄러(POL-05, Phase 10/12)의 몫이다.
 *
 * <p>POL-05 자동 결제(초기 결제/결제수단 등록)는 Phase 10 에서 연동한다. 지금은
 * paymentMethodId 를 보관만 한다.
 */
@Service
public class RecurringCareBookingService {

    private static final Logger log = LoggerFactory.getLogger(RecurringCareBookingService.class);

    /** 종료일 미지정 시 회차를 생성할 지평(일). */
    static final int OPEN_ENDED_HORIZON_DAYS = 90;

    private final RecurringCareBookingDao dao;
    private final CareBookingDao careBookingDao;

    public RecurringCareBookingService(RecurringCareBookingDao dao, CareBookingDao careBookingDao) {
        this.dao = dao;
        this.careBookingDao = careBookingDao;
    }

    /**
     * 정기 돌봄 신청 (POST /recurring-carebookings). 보호자 전용.
     *
     * @throws BusinessException INVALID_SCHEDULE(400) · SITTER_NOT_FOUND(404)
     */
    @Transactional
    public RecurringCareBooking create(RecurringCreateRequest request) {
        RecurringCareBooking recurring = request.toDomain();

        // 400: 일정 정보 유효성 (반복 요일 비어있음/시간·날짜 순서)
        if (recurring.getRepeatDays().isEmpty()
                || !recurring.getStartTime().isBefore(recurring.getEndTime())
                || (recurring.getEndDate() != null
                        && recurring.getEndDate().isBefore(recurring.getStartDate()))) {
            throw new BusinessException(ErrorCode.INVALID_SCHEDULE);
        }
        // 404: 시터 존재 확인 (충돌 J — 공유 DB 직접 조회)
        if (!careBookingDao.sitterExists(recurring.getSitterId())) {
            throw new BusinessException(ErrorCode.SITTER_NOT_FOUND);
        }

        recurring.setId(UUID.randomUUID());
        dao.insertRecurring(recurring);
        dao.insertRepeatDays(recurring.getId(), recurring.getRepeatDays());

        List<RecurringCareBookingSession> sessions = generateSessions(recurring);
        if (!sessions.isEmpty()) {
            dao.insertSessions(sessions, recurring.getOwnerId());
        }
        log.info("정기 돌봄 신청: recurringId={}, 요일={}, 회차수={}",
                recurring.getId(), recurring.getRepeatDays(), sessions.size());
        return recurring;
    }

    /**
     * 반복 요일에 해당하는 [startDate, horizon] 구간의 회차를 하나씩 생성한다.
     *
     * <p>지평은 endDate 유무와 무관하게 최대 {@link #OPEN_ENDED_HORIZON_DAYS}일로 <b>상한</b>을 둔다.
     * endDate 가 지평보다 먼 미래여도(예: 2099년) 회차를 무제한 만들지 않는다 — 단일 다중행 INSERT 의
     * 바인드 파라미터가 PostgreSQL 한도(65535)를 넘어 요청 전체가 실패하는 것을 막는다(어드버서리얼
     * 리뷰 확정 결함). 지평 너머 회차는 주간 자동 결제 스케줄러(POL-05, Phase 10/12)가 연장 생성한다.
     */
    private List<RecurringCareBookingSession> generateSessions(RecurringCareBooking r) {
        LocalDate cap = r.getStartDate().plusDays(OPEN_ENDED_HORIZON_DAYS);
        LocalDate horizon = (r.getEndDate() != null && r.getEndDate().isBefore(cap))
                ? r.getEndDate()
                : cap;
        Set<DayOfWeek> days = EnumSet.copyOf(r.getRepeatDays());
        List<RecurringCareBookingSession> sessions = new ArrayList<>();
        for (LocalDate d = r.getStartDate(); !d.isAfter(horizon); d = d.plusDays(1)) {
            if (days.contains(d.getDayOfWeek())) {
                sessions.add(RecurringCareBookingSession.builder()
                        .id(UUID.randomUUID())
                        .recurringCareBookingId(r.getId())
                        .scheduledDate(d)
                        .sitterId(r.getSitterId())
                        .status(SessionStatus.SCHEDULED)
                        .sitterUnavailable(false)
                        .build());
            }
        }
        return sessions;
    }

    /**
     * 정기 돌봄 회차 건너뛰기 (PATCH .../sessions/{id}/skip). 시터 전용. SCHEDULED → SKIPPED.
     *
     * @throws BusinessException BOOKING_OR_SESSION_NOT_FOUND(404) · FORBIDDEN_ACCESS(403)
     *                           · INVALID_SESSION_STATUS(400)
     */
    @Transactional
    public RecurringCareBookingSession skipSession(
            UUID recurringId, UUID sessionId, String skipReason, UUID requesterUserId) {

        // 404: 정기 돌봄 존재 확인 (sitterId 도 함께 얻어 소유권 검사)
        UUID recurringSitterId = dao.findSitterIdOfRecurring(recurringId);
        if (recurringSitterId == null) {
            throw new BusinessException(ErrorCode.BOOKING_OR_SESSION_NOT_FOUND);
        }
        // 403: 해당 정기 돌봄의 시터만 (충돌 Q — userId→sitters.id 매핑)
        UUID requesterSitterId = careBookingDao.findSitterIdByUserId(requesterUserId);
        if (requesterSitterId == null || !requesterSitterId.equals(recurringSitterId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
        // 404: 회차가 해당 정기 돌봄에 속하는지
        RecurringCareBookingSession session = dao.findSession(recurringId, sessionId);
        if (session == null) {
            throw new BusinessException(ErrorCode.BOOKING_OR_SESSION_NOT_FOUND);
        }

        // CAS: SCHEDULED 일 때만 SKIPPED. 0 건이면 이미 처리됨 → 400
        int updated = dao.skipSession(sessionId, skipReason, requesterUserId);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.INVALID_SESSION_STATUS);
        }
        session.setStatus(SessionStatus.SKIPPED);
        session.setSitterUnavailable(true);
        log.info("정기 돌봄 회차 건너뛰기: recurringId={}, sessionId={}", recurringId, sessionId);
        return session;
    }
}
