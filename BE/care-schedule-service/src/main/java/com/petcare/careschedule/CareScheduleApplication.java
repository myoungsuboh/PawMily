package com.petcare.careschedule;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * SVC-05 돌봄 일정 서비스
 *
 * <p>책임 Aggregate: CareSchedule (AGG-04)
 *
 * <p>담당 API: POST /api/v1/careschedules — 돌봄 일정 등록
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.petcare.careschedule", "com.petcare.common.error", "com.petcare.common.security"})
public class CareScheduleApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareScheduleApplication.class, args);
    }

    /** skills/backEnd/testing-junit-mockito.md 규칙 5: 시간 의존(과거 날짜) 검증용 Clock. UTC 고정. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
