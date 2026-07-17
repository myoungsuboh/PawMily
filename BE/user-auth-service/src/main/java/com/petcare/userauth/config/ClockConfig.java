package com.petcare.userauth.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 시간 소스.
 *
 * <p>skills/backEnd/testing-junit-mockito.md 규칙 5:
 * "시간 의존 코드는 Clock 을 주입해 결정적으로 테스트한다"
 *
 * <p>토큰 만료·회전은 전부 시간에 의존하므로 {@code Instant.now()} 를 직접 부르지 않는다.
 * 테스트에서는 {@code Clock.fixed(...)} 로 교체해 만료·재사용 시나리오를 결정적으로 검증한다.
 *
 * <p>UTC 고정: 스펙의 모든 datetime 이 UTC 기준이고 DB 도 TIMESTAMPTZ 이다.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
