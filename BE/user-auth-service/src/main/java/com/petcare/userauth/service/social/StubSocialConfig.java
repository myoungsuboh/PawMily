package com.petcare.userauth.service.social;

import com.petcare.userauth.domain.SocialProvider;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

/**
 * 개발용 스텁 소셜 검증기 등록 — {@code local-stub-social} 프로필 전용.
 *
 * <p>근거: _workspace/decisions.md DEC-06 (사용자 확인 완료) —
 * 실제 Google/Kakao 개발자 키를 발급받기 전에도 로그인 흐름 전체를 검증하기 위함.
 */
@Configuration
@Profile("local-stub-social")
public class StubSocialConfig {

    private static final Logger log = LoggerFactory.getLogger(StubSocialConfig.class);

    private final Environment environment;

    public StubSocialConfig(Environment environment) {
        this.environment = environment;
    }

    /**
     * 운영/스테이징에서 스텁이 살아나는 것을 기동 시점에 차단한다.
     *
     * <p>스텁 로그인은 아무 이메일로나 임의 계정에 로그인할 수 있게 하므로, 운영에 새어 들어가면
     * 인증이 통째로 무력화된다. 설정 실수를 코드로 막는다 (fail-fast).
     */
    @PostConstruct
    void guardAgainstProduction() {
        for (String profile : environment.getActiveProfiles()) {
            String p = profile.toLowerCase();
            if (p.contains("prod") || p.contains("staging")) {
                throw new IllegalStateException(
                        "local-stub-social 프로필은 운영/스테이징에서 사용할 수 없습니다. 활성 프로필: " + p
                                + " — 실제 소셜 키를 설정하고 이 프로필을 끄세요.");
            }
        }
        log.warn("""

                ============================================================
                  ⚠️  개발용 스텁 소셜 로그인 활성화됨 (local-stub-social)
                  실제 Google/Kakao 검증을 수행하지 않습니다. 로컬 전용입니다.
                  토큰 형식: stub:<socialId>:<email>
                  실제 전환: GOOGLE_CLIENT_ID / Kakao 키를 설정하고
                            이 프로필을 끄면 실제 검증기로 자동 교체됩니다.
                ============================================================
                """);
    }

    @Bean
    public SocialAccountVerifier stubGoogleVerifier() {
        return new StubSocialVerifier(SocialProvider.GOOGLE);
    }

    @Bean
    public SocialAccountVerifier stubKakaoVerifier() {
        return new StubSocialVerifier(SocialProvider.KAKAO);
    }
}
