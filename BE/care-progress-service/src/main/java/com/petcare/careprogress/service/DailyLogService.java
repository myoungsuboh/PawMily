package com.petcare.careprogress.service;

import com.petcare.careprogress.dao.BookingAccessDao;
import com.petcare.careprogress.dao.DailyLogDao;
import com.petcare.careprogress.domain.BookingRef;
import com.petcare.careprogress.domain.DailyLog;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 돌봄일지 작성 (story_04_1).
 *
 * <p>sitterId·petId 는 예약에서 파생하고, logTime 은 서버가 기록한다(입력 신뢰 금지).
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 비즈니스 로직은 서비스에.
 */
@Service
public class DailyLogService {

    private static final Logger log = LoggerFactory.getLogger(DailyLogService.class);

    private final DailyLogDao dao;
    private final BookingAccessDao bookingAccess;
    private final Clock clock;

    public DailyLogService(DailyLogDao dao, BookingAccessDao bookingAccess, Clock clock) {
        this.dao = dao;
        this.bookingAccess = bookingAccess;
        this.clock = clock;
    }

    /**
     * 돌봄일지 작성 (POST /carebookings/{id}/dailylogs). 시터 전용.
     *
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403)
     */
    @Transactional
    public DailyLog create(UUID bookingId, String memo, String imageUrl, UUID requesterUserId) {
        BookingRef booking = bookingAccess.findBookingRef(bookingId);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND);
        }
        // 소유권: 해당 돌봄의 시터만 (booking.sitterId=sitters.id 를 요청자 시터 id 와 비교, 충돌 Q)
        UUID requesterSitterId = bookingAccess.findSitterIdByUserId(requesterUserId);
        if (requesterSitterId == null || !requesterSitterId.equals(booking.sitterId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        DailyLog dailyLog = DailyLog.builder()
                .id(UUID.randomUUID())
                .careBookingId(bookingId)
                .sitterId(booking.sitterId())
                .petId(booking.petId())
                .memo(memo)
                .imageUrl(imageUrl)
                .logTime(OffsetDateTime.now(clock))
                // 감사 컬럼 created_by 는 '작성한 사용자'(users.id) — 다른 테이블과 동일 규약
                // (skills/db/soft-delete-soft-delete-audit.md 규칙 2). sitterId(sitters.id) 가 아니다.
                .createdBy(requesterUserId)
                .build();
        dao.insert(dailyLog);
        log.info("돌봄일지 작성: logId={}, bookingId={}", dailyLog.getId(), bookingId);
        return dailyLog;
    }
}
