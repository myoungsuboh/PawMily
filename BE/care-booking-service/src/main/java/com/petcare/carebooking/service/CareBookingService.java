package com.petcare.carebooking.service;

import com.petcare.carebooking.dao.CareBookingDao;
import com.petcare.carebooking.domain.BookingStatus;
import com.petcare.carebooking.domain.CareBooking;
import com.petcare.carebooking.dto.CareBookingCreateRequest;
import com.petcare.carebooking.dto.TimelineEvent;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 돌봄 예약 서비스 — 신청(apply) · 수락(accept) · 타임라인(timeline).
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 비즈니스 규칙은 서비스에.
 * <p>skills/db/mybatis-mybatis-mapper.md 규칙 3: 상태 전이는 CAS 로 경합 차단.
 */
@Service
public class CareBookingService {

    private static final Logger log = LoggerFactory.getLogger(CareBookingService.class);

    private final CareBookingDao dao;

    public CareBookingService(CareBookingDao dao) {
        this.dao = dao;
    }

    /**
     * 돌봄 신청 (POST /carebookings). 상태 PENDING 으로 생성.
     *
     * @throws BusinessException INVALID_INPUT(400) · SITTER_NOT_FOUND(404) · SITTER_UNAVAILABLE(409)
     */
    @Transactional
    public CareBooking apply(CareBookingCreateRequest request) {
        // 교차 필드 검증 (validation-bean 규칙 6: 다중 필드 규칙은 서비스에서)
        if (request.isVisitingWithoutTime()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        if (request.startDate().isAfter(request.endDate())) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        // 404: 시터 존재 확인 (충돌 J — 공유 DB 직접 조회)
        if (!dao.sitterExists(request.sitterId())) {
            throw new BusinessException(ErrorCode.SITTER_NOT_FOUND);
        }
        // 409: 요청 구간 가용성 확인
        if (!dao.isSitterAvailable(request.sitterId(), request.startDate(), request.endDate())) {
            throw new BusinessException(ErrorCode.SITTER_UNAVAILABLE);
        }

        CareBooking booking = request.toDomain();
        booking.setId(UUID.randomUUID());
        dao.insert(booking);
        log.info("돌봄 신청 생성: bookingId={}, sitterId={}, {}~{}",
                booking.getId(), booking.getSitterId(), booking.getStartDate(), booking.getEndDate());
        return booking;
    }

    /**
     * 돌봄 수락 (PATCH /carebookings/{id}/accept). PENDING → ACCEPTED.
     *
     * @param bookingId 예약 식별자
     * @param requesterUserId 요청 시터의 userId (JWT sub)
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403) · INVALID_STATUS(400)
     */
    @Transactional
    public CareBooking accept(UUID bookingId, UUID requesterUserId) {
        CareBooking booking = dao.findById(bookingId);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND);
        }

        // 소유권: booking.sitterId(=sitters.id) 를 요청자의 시터 id 와 비교 (충돌 Q)
        UUID requesterSitterId = dao.findSitterIdByUserId(requesterUserId);
        if (requesterSitterId == null || !requesterSitterId.equals(booking.getSitterId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        // 이중 예약 방지 (충돌 R). apply 시점 가용성 검사는 '이미 ACCEPTED 인' 예약만 보므로,
        // 두 신청이 모두 PENDING 인 동안 생성되면 서로를 못 본다. 확정 직전에 다시 검사한다.
        // 같은 시터에 대한 동시 accept 는 자문 잠금으로 직렬화해 경합(TOCTOU)까지 막는다.
        dao.lockSitter(booking.getSitterId());
        if (dao.existsOverlappingAccepted(
                booking.getSitterId(), booking.getStartDate(), booking.getEndDate(), bookingId)) {
            log.warn("이중 예약 차단: bookingId={}, sitterId={}, {}~{}",
                    bookingId, booking.getSitterId(), booking.getStartDate(), booking.getEndDate());
            throw new BusinessException(ErrorCode.SITTER_UNAVAILABLE);
        }

        // CAS: PENDING 일 때만 갱신. 0 건이면 이미 처리됨 → 400 INVALID_STATUS
        int updated = dao.accept(bookingId, requesterUserId);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.INVALID_STATUS);
        }

        booking.setStatus(BookingStatus.ACCEPTED);
        log.info("돌봄 수락: bookingId={}, sitterUserId={}", bookingId, requesterUserId);
        return booking;
    }

    /**
     * 돌봄 타임라인 조회 (GET /carebookings/{id}/timeline).
     *
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403)
     */
    @Transactional(readOnly = true)
    public List<TimelineEvent> timeline(UUID bookingId, UUID requesterUserId) {
        CareBooking booking = dao.findById(bookingId);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND);
        }

        // 소유권: 보호자(ownerId==userId) 또는 시터(sitters.id 매핑) 만 조회 가능
        boolean isOwner = booking.getOwnerId().equals(requesterUserId);
        boolean isSitter = false;
        if (!isOwner) {
            UUID requesterSitterId = dao.findSitterIdByUserId(requesterUserId);
            isSitter = requesterSitterId != null && requesterSitterId.equals(booking.getSitterId());
        }
        if (!isOwner && !isSitter) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        return dao.findTimeline(bookingId);
    }
}
