package com.petcare.careschedule.dto;

import com.petcare.careschedule.domain.CareSchedule;
import com.petcare.careschedule.domain.ScheduleType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * POST /api/v1/careschedules 요청 본문.
 *
 * <p>1_spack.md 요청 본문 표 그대로:
 * <pre>
 * | petId               | uuid    | O | | 펫 고유 식별자 |
 * | userId              | uuid    | O | | 사용자 고유 식별자 |
 * | type                | enum    | O | VACCINATION|WALK|FEEDING|GROOMING|MEDICATION|ETC |
 * | date                | date    | O | YYYY-MM-DD, future_date |
 * | time                | string  | - | HH:MM |
 * | notificationEnabled | boolean | - | |
 * | isRecurring         | boolean | - | |
 * | repeatEndDate       | date    | - | after_date:date (반복 일정 시 필수) |
 * </pre>
 *
 * <p>past date(POL-06) 와 반복 종료일 검증은 서비스에서 수행한다 (Clock 필요).
 * <p>skills/backEnd/validation-validation-bean.md 규칙 4: 제약을 입력 모델에 선언적으로.
 */
public record CareScheduleCreateRequest(
        @NotNull(message = "petId 는 필수입니다")
        UUID petId,

        @NotNull(message = "userId 는 필수입니다")
        UUID userId,

        @NotNull(message = "일정 종류는 필수입니다")
        ScheduleType type,

        @NotNull(message = "일정 날짜는 필수입니다")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate date,

        @DateTimeFormat(pattern = "HH:mm")
        LocalTime time,

        Boolean notificationEnabled,

        Boolean isRecurring,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate repeatEndDate) {

    /** 도메인 모델로 변환. 선택 boolean 필드는 기본 false. */
    public CareSchedule toDomain() {
        return CareSchedule.builder()
                .petId(petId)
                .userId(userId)
                .type(type)
                .scheduledDate(date)
                .scheduledTime(time)
                .notificationEnabled(notificationEnabled != null ? notificationEnabled : Boolean.FALSE)
                .isRecurring(isRecurring != null ? isRecurring : Boolean.FALSE)
                .repeatEndDate(repeatEndDate)
                .build();
    }

    /** 반복 일정인데 종료일이 없으면 유효하지 않다 (스펙: 반복 일정 시 repeatEndDate 필수). */
    public boolean isRecurringWithoutEnd() {
        return Boolean.TRUE.equals(isRecurring) && repeatEndDate == null;
    }
}
