package com.petcare.careschedule.service;

import com.petcare.careschedule.dao.CareScheduleDao;
import com.petcare.careschedule.domain.CareSchedule;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 돌봄 일정 등록 (story_02_1).
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 비즈니스 로직은 서비스에
 * <p>skills/backEnd/testing-junit-mockito.md 규칙 5: 시간 의존(과거 날짜 검증)은 Clock 주입
 *
 * <p>도메인 이벤트 CareScheduleCreated(EVT-03) 발행은 Phase 12 에서 추가.
 */
@Service
public class CareScheduleService {

    private static final Logger log = LoggerFactory.getLogger(CareScheduleService.class);

    private final CareScheduleDao dao;
    private final Clock clock;

    public CareScheduleService(CareScheduleDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock;
    }

    /**
     * 돌봄 일정 등록 (POST /api/v1/careschedules).
     *
     * @throws BusinessException INVALID_INPUT (400) — POL-06: 과거 날짜 또는 반복 종료일 오류
     */
    @Transactional
    public CareSchedule register(CareSchedule schedule, boolean recurringWithoutEnd) {
        LocalDate today = LocalDate.now(clock);

        // POL-06: 과거 날짜로 일정을 등록하려 하면 거부한다 (신규 등록 시 scheduleDate >= now)
        if (schedule.getScheduledDate().isBefore(today)) {
            log.warn("과거 날짜 일정 등록 거부: {}", schedule.getScheduledDate());
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        // 반복 일정인데 종료일이 없으면 거부
        if (recurringWithoutEnd) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        // 반복 종료일은 시작일보다 '엄격히 이후'여야 한다 (1_spack.md 제약 after_date:date).
        // 같은 날(==)이면 반복 구간이 성립하지 않으므로 거부한다.
        if (schedule.getRepeatEndDate() != null
                && !schedule.getRepeatEndDate().isAfter(schedule.getScheduledDate())) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        schedule.setId(UUID.randomUUID());
        dao.insert(schedule);
        log.info("돌봄 일정 등록: scheduleId={}, petId={}, type={}",
                schedule.getId(), schedule.getPetId(), schedule.getType());
        return schedule;
    }
}
