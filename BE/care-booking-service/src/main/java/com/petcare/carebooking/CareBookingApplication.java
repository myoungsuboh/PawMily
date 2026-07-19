package com.petcare.carebooking;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * SVC-04 돌봄 예약 서비스
 *
 * <p>책임 Aggregate: CareBooking (AGG-02), PreMeeting, RecurringCareBooking (AGG-03)
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 *
 * <p>모든 엔드포인트가 🔒 인증 필요 — common.security(ResourceSecurityConfig, 인증 기본)와
 * common.error(전역 예외 핸들러)를 컴포넌트 스캔한다.
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.petcare.carebooking", "com.petcare.common.error", "com.petcare.common.security"})
public class CareBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareBookingApplication.class, args);
    }

    /** 사전 미팅 미래 시각 검증용 Clock. UTC 고정 (scheduledTime 이 UTC 기준). */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}