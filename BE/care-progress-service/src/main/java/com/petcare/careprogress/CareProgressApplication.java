package com.petcare.careprogress;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * SVC-06 돌봄 진행 서비스
 *
 * <p>책임 Aggregate: DailyLog (AGG-05), WalkRecord (AGG-06)
 *
 * <p>담당 API(Phase 8): POST /api/v1/carebookings/{bookingId}/dailylogs — 돌봄일지 작성
 *
 * <p>모든 엔드포인트 🔒 인증 필요 — common.security(인증 기본)와 common.error 를 컴포넌트 스캔.
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.petcare.careprogress", "com.petcare.common.error", "com.petcare.common.security"})
public class CareProgressApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareProgressApplication.class, args);
    }

    /** 돌봄일지 작성 시각(logTime, UTC) 기록용 Clock. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
