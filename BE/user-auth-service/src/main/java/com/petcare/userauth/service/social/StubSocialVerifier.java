package com.petcare.userauth.service.social;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.domain.SocialProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 로컬 개발 전용 소셜 검증기 — 실제 Google/Kakao 개발자 키 없이 로그인 흐름을 검증하기 위한 것.
 *
 * <p><b>대체 범위는 외부 소셜 제공자뿐이다.</b> FE → BE → DB 의 주 경로(로그인 화면 →
 * 실제 REST 호출 → 실제 JWT 발급 → 실제 DB 저장)는 전부 진짜로 동작한다.
 * 00-ORCHESTRATOR 의 "no mock or hardcoded data left on the primary path" 는 화면이 실제 BE API 에
 * 연결되어야 한다는 뜻이며, 여기서 대체되는 것은 제3자 OAuth 제공자뿐이다.
 *
 * <p><b>토큰 형식</b>: {@code stub:<socialId>:<email>} (예: {@code stub:1001:owner@test.local})
 * <br>그 외 형식은 실제 제공자와 동일하게 400 INVALID_TOKEN 을 낸다 — 에러 경로도 함께 검증된다.
 *
 * <p>등록은 {@link StubSocialConfig} 가 하며 {@code local-stub-social} 프로필에서만 활성화된다.
 * 실제 검증기는 {@code @Profile("!local-stub-social")} 이므로 프로필을 끄면 자동으로 교체된다.
 *
 * <p>근거: _workspace/decisions.md DEC-06 (사용자 확인 완료)
 */
public class StubSocialVerifier implements SocialAccountVerifier {

    private static final Logger log = LoggerFactory.getLogger(StubSocialVerifier.class);
    private static final String STUB_PREFIX = "stub:";

    private final SocialProvider provider;

    public StubSocialVerifier(SocialProvider provider) {
        this.provider = provider;
    }

    @Override
    public SocialProvider provider() {
        return provider;
    }

    @Override
    public SocialAccount verify(String token) {
        // 실제 제공자와 동일한 실패 동작 — 형식이 틀리면 400 INVALID_TOKEN
        if (token == null || !token.startsWith(STUB_PREFIX)) {
            log.warn("스텁 토큰 형식 오류 — 기대: stub:<socialId>:<email>");
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        String[] parts = token.substring(STUB_PREFIX.length()).split(":", 2);
        if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
            log.warn("스텁 토큰 파싱 실패 — 기대: stub:<socialId>:<email>");
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        String socialId = parts[0];
        String email = parts[1];
        // 실제 제공자도 이메일이 없으면 거부한다 (User.email 은 필수·유니크)
        if (!email.contains("@")) {
            log.warn("스텁 토큰의 이메일 형식 오류");
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        log.info("스텁 로그인 검증 통과: provider={}, socialId={}", provider, socialId);
        return new SocialAccount(socialId, email);
    }
}
