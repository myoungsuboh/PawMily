package com.petcare.carebooking.service;

import com.petcare.carebooking.dao.CareBookingDao;
import com.petcare.carebooking.dao.PreMeetingDao;
import com.petcare.carebooking.domain.BookingStatus;
import com.petcare.carebooking.domain.CareBooking;
import com.petcare.carebooking.domain.PreMeeting;
import com.petcare.carebooking.domain.PreMeetingStatus;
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
 * 사전 미팅 서비스 — 예약(보호자) · 상태 변경(시터 수락/거절).
 *
 * <p>사전 미팅은 '돌봄 확정 전' 단계다: 돌봄이 이미 확정(ACCEPTED)된 뒤에는 예약할 수 없다.
 * <p>skills/backEnd/testing-junit-mockito.md 규칙 5: 미래 시각 검증은 Clock 주입.
 */
@Service
public class PreMeetingService {

    private static final Logger log = LoggerFactory.getLogger(PreMeetingService.class);

    private final PreMeetingDao preMeetingDao;
    private final CareBookingDao careBookingDao;
    private final Clock clock;

    public PreMeetingService(PreMeetingDao preMeetingDao, CareBookingDao careBookingDao, Clock clock) {
        this.preMeetingDao = preMeetingDao;
        this.careBookingDao = careBookingDao;
        this.clock = clock;
    }

    /**
     * 사전 미팅 예약 (POST /carebookings/{id}/premeetings). 보호자 전용.
     *
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403) · INVALID_MEETING_TIME(400)
     */
    @Transactional
    public PreMeeting create(UUID bookingId, OffsetDateTime scheduledTime, UUID requesterUserId) {
        CareBooking booking = careBookingDao.findById(bookingId);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND);
        }
        // 소유권: 해당 돌봄의 보호자만 (ownerId 는 users.id 이므로 직접 비교)
        if (!booking.getOwnerId().equals(requesterUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
        // 400: 과거 시각이거나 이미 돌봄이 확정(PENDING 아님)된 경우
        if (scheduledTime.isBefore(OffsetDateTime.now(clock))
                || booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_MEETING_TIME);
        }

        PreMeeting meeting = PreMeeting.builder()
                .id(UUID.randomUUID())
                .careBookingId(bookingId)
                .ownerId(booking.getOwnerId())
                .sitterId(booking.getSitterId())
                .scheduledTime(scheduledTime)
                .status(PreMeetingStatus.PENDING)
                .build();
        preMeetingDao.insert(meeting);
        log.info("사전 미팅 예약: meetingId={}, bookingId={}", meeting.getId(), bookingId);
        return meeting;
    }

    /**
     * 사전 미팅 상태 변경 (PATCH /premeetings/{id}/status). 시터 전용, ACCEPTED|CANCELLED.
     *
     * @throws BusinessException MEETING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403) · INVALID_STATUS_TRANSITION(400)
     */
    @Transactional
    public PreMeeting updateStatus(UUID meetingId, PreMeetingStatus target, UUID requesterUserId) {
        PreMeeting meeting = preMeetingDao.findById(meetingId);
        if (meeting == null) {
            throw new BusinessException(ErrorCode.MEETING_NOT_FOUND);
        }
        // 소유권: meeting.sitterId(=sitters.id) 를 요청자의 시터 id 와 비교 (충돌 Q)
        UUID requesterSitterId = careBookingDao.findSitterIdByUserId(requesterUserId);
        if (requesterSitterId == null || !requesterSitterId.equals(meeting.getSitterId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        // CAS: PENDING 일 때만 전이. 0 건이면 이미 처리됨 → 400
        int updated = preMeetingDao.updateStatus(meetingId, target, requesterUserId);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION);
        }
        meeting.setStatus(target);
        log.info("사전 미팅 상태 변경: meetingId={}, status={}", meetingId, target);
        return meeting;
    }
}
