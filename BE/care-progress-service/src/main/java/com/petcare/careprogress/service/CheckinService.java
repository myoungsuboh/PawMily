package com.petcare.careprogress.service;

import com.petcare.careprogress.dao.BookingAccessDao;
import com.petcare.careprogress.dao.CheckinCheckoutDao;
import com.petcare.careprogress.domain.BookingRef;
import com.petcare.careprogress.domain.CheckType;
import com.petcare.careprogress.domain.CheckinCheckoutRecord;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 돌봄 체크인/체크아웃 (story_04_3).
 *
 * <p>POL-08: 체크인 기록 없이 체크아웃 불가. 체크인/체크아웃은 각각 한 번만.
 */
@Service
public class CheckinService {

    private static final Logger log = LoggerFactory.getLogger(CheckinService.class);

    private final CheckinCheckoutDao dao;
    private final BookingAccessDao bookingAccess;
    private final Clock clock;

    public CheckinService(CheckinCheckoutDao dao, BookingAccessDao bookingAccess, Clock clock) {
        this.dao = dao;
        this.bookingAccess = bookingAccess;
        this.clock = clock;
    }

    /**
     * 체크인 (POST /carebookings/{id}/checkin). 시터 전용.
     *
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403) · ALREADY_CHECKED_IN(400)
     */
    @Transactional
    public CheckinCheckoutRecord checkin(UUID bookingId, UUID requesterUserId) {
        UUID sitterId = verifySitterOwnership(bookingId, requesterUserId);
        if (dao.existsType(bookingId, CheckType.CHECKIN)) {
            throw new BusinessException(ErrorCode.ALREADY_CHECKED_IN);
        }
        try {
            return insert(bookingId, sitterId, CheckType.CHECKIN, requesterUserId);
        } catch (DuplicateKeyException e) {
            // 동시 요청 경합 — 부분 UNIQUE 인덱스(ux_checkin_booking_type)가 막은 것 (충돌 백스톱)
            throw new BusinessException(ErrorCode.ALREADY_CHECKED_IN);
        }
    }

    /**
     * 체크아웃 (POST /carebookings/{id}/checkout). 시터 전용.
     *
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403)
     *                           · NO_CHECKIN_RECORD(400) · ALREADY_CHECKED_OUT(409)
     */
    @Transactional
    public CheckinCheckoutRecord checkout(UUID bookingId, UUID requesterUserId) {
        UUID sitterId = verifySitterOwnership(bookingId, requesterUserId);
        // POL-08: 체크인 없이 체크아웃 금지
        if (!dao.existsType(bookingId, CheckType.CHECKIN)) {
            throw new BusinessException(ErrorCode.NO_CHECKIN_RECORD);
        }
        if (dao.existsType(bookingId, CheckType.CHECKOUT)) {
            throw new BusinessException(ErrorCode.ALREADY_CHECKED_OUT);
        }
        try {
            return insert(bookingId, sitterId, CheckType.CHECKOUT, requesterUserId);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.ALREADY_CHECKED_OUT);
        }
    }

    /** 예약 존재(404) + 시터 소유권(403) 검사 후 예약의 sitterId 를 반환. */
    private UUID verifySitterOwnership(UUID bookingId, UUID requesterUserId) {
        BookingRef booking = bookingAccess.findBookingRef(bookingId);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND);
        }
        UUID requesterSitterId = bookingAccess.findSitterIdByUserId(requesterUserId);
        if (requesterSitterId == null || !requesterSitterId.equals(booking.sitterId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
        return booking.sitterId();
    }

    private CheckinCheckoutRecord insert(UUID bookingId, UUID sitterId, CheckType type, UUID userId) {
        CheckinCheckoutRecord record = CheckinCheckoutRecord.builder()
                .id(UUID.randomUUID())
                .careBookingId(bookingId)
                .sitterId(sitterId)
                .type(type)
                .recordedAt(OffsetDateTime.now(clock))
                .createdBy(userId)
                .build();
        dao.insert(record);
        log.info("{} 기록: recordId={}, bookingId={}", type, record.getId(), bookingId);
        return record;
    }
}
