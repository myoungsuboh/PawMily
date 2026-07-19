package com.petcare.careprogress.service;

import com.petcare.careprogress.dao.BookingAccessDao;
import com.petcare.careprogress.dao.WalkDao;
import com.petcare.careprogress.domain.BookingRef;
import com.petcare.careprogress.domain.WalkPathPoint;
import com.petcare.careprogress.domain.WalkRecord;
import com.petcare.careprogress.domain.WalkStatus;
import com.petcare.careprogress.dto.WalkPathPointDto;
import com.petcare.careprogress.dto.WalkResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 산책 경로 기록 시작/종료/조회 (story_04_5).
 *
 * <p>POL-13: 산책 기록은 시작·종료 버튼으로만 활성화 — 한 예약에 진행 중 산책은 하나만.
 * <p>종료 시 좌표로 PostGIS geography 거리를 계산해 저장한다(skills/db/postgis 규칙 1).
 */
@Service
public class WalkService {

    private static final Logger log = LoggerFactory.getLogger(WalkService.class);

    private final WalkDao dao;
    private final BookingAccessDao bookingAccess;
    private final Clock clock;

    public WalkService(WalkDao dao, BookingAccessDao bookingAccess, Clock clock) {
        this.dao = dao;
        this.bookingAccess = bookingAccess;
        this.clock = clock;
    }

    /**
     * 산책 시작 (POST .../walks/start). 시터 전용.
     *
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403) · ALREADY_STARTED(400)
     */
    @Transactional
    public WalkRecord start(UUID bookingId, UUID requesterUserId) {
        UUID sitterId = verifySitterOwnership(bookingId, requesterUserId);
        if (dao.findInProgressWalk(bookingId) != null) {
            throw new BusinessException(ErrorCode.ALREADY_STARTED);
        }
        WalkRecord walk = WalkRecord.builder()
                .id(UUID.randomUUID())
                .careBookingId(bookingId)
                .sitterId(sitterId)
                .startTime(OffsetDateTime.now(clock))
                .status(WalkStatus.IN_PROGRESS)
                .createdBy(requesterUserId)
                .build();
        try {
            dao.insertWalk(walk);
        } catch (DuplicateKeyException e) {
            // 동시 시작 경합 — 부분 UNIQUE 인덱스(ux_walk_in_progress)가 두 번째 IN_PROGRESS 를 차단
            throw new BusinessException(ErrorCode.ALREADY_STARTED);
        }
        log.info("산책 시작: walkId={}, bookingId={}", walk.getId(), bookingId);
        return walk;
    }

    /**
     * 산책 종료 (POST .../walks/end). 시터 전용. 좌표 저장 + 거리 계산 + COMPLETED.
     *
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403) · WALK_NOT_FOUND(404)
     */
    @Transactional
    public WalkRecord end(UUID bookingId, List<WalkPathPointDto> pathPoints, UUID requesterUserId) {
        verifySitterOwnership(bookingId, requesterUserId);
        WalkRecord walk = dao.findInProgressWalk(bookingId);
        if (walk == null) {
            throw new BusinessException(ErrorCode.WALK_NOT_FOUND);
        }
        OffsetDateTime endTime = OffsetDateTime.now(clock);

        // 좌표 저장 → 거리 계산이 이 좌표를 읽으므로 endWalk 보다 먼저 넣는다.
        // timestamp 미제공 시 recorded_at 을 리스트 순서대로 단조 증가(ms)시켜, 거리 계산·조회의
        // ORDER BY recorded_at 이 입력 순서를 그대로 따르도록 한다(모두 같은 값이면 순서 비결정적).
        List<WalkPathPoint> points = new ArrayList<>(pathPoints.size());
        for (int i = 0; i < pathPoints.size(); i++) {
            WalkPathPointDto p = pathPoints.get(i);
            points.add(WalkPathPoint.builder()
                    .id(UUID.randomUUID())
                    .walkRecordId(walk.getId())
                    .latitude(p.latitude())
                    .longitude(p.longitude())
                    .recordedAt(p.timestamp() != null ? p.timestamp() : endTime.plusNanos(i * 1_000_000L))
                    .build());
        }
        dao.insertPathPoints(points);

        int updated = dao.endWalk(walk.getId(), endTime, requesterUserId);
        if (updated == 0) {
            // 경합으로 그 사이 종료됨 — 진행 중 산책이 더는 없음
            throw new BusinessException(ErrorCode.WALK_NOT_FOUND);
        }
        walk.setEndTime(endTime);
        walk.setStatus(WalkStatus.COMPLETED);
        log.info("산책 종료: walkId={}, 좌표 {}개", walk.getId(), points.size());
        return walk;
    }

    /**
     * 산책 경로 조회 (GET .../walks). 보호자·시터. 최근 산책 1건.
     *
     * @throws BusinessException BOOKING_NOT_FOUND(404) · FORBIDDEN_ACCESS(403)
     */
    @Transactional(readOnly = true)
    public WalkResponse getWalks(UUID bookingId, UUID requesterUserId) {
        BookingRef booking = bookingAccess.findBookingRef(bookingId);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND);
        }
        boolean isOwner = booking.ownerId().equals(requesterUserId);
        boolean isSitter = false;
        if (!isOwner) {
            UUID requesterSitterId = bookingAccess.findSitterIdByUserId(requesterUserId);
            isSitter = requesterSitterId != null && requesterSitterId.equals(booking.sitterId());
        }
        if (!isOwner && !isSitter) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        WalkRecord walk = dao.findLatestWalk(bookingId);
        if (walk == null) {
            return WalkResponse.empty();
        }
        List<WalkPathPointDto> points = dao.findPathPoints(walk.getId());
        return new WalkResponse(walk.getId(), walk.getStartTime(), walk.getEndTime(), points);
    }

    /** 예약 존재(404) + 시터 소유권(403) 검사 후 예약의 sitterId 반환. */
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
}
