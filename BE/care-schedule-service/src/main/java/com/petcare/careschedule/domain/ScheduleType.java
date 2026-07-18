package com.petcare.careschedule.domain;

/**
 * 돌봄 일정 종류.
 *
 * <p>1_spack.md POST /careschedules: {@code enum: VACCINATION|WALK|FEEDING|GROOMING|MEDICATION|ETC}
 * <p>DB CHECK 제약 ck_care_schedules_type 과 동일. 대문자 저장이라 기본 EnumTypeHandler 로 처리된다.
 */
public enum ScheduleType {
    VACCINATION,
    WALK,
    FEEDING,
    GROOMING,
    MEDICATION,
    ETC
}
