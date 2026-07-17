package com.petcare.userauth.service;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.domain.SocialProvider;
import com.petcare.userauth.service.social.SocialAccount;
import com.petcare.userauth.service.social.SocialAccountVerifier;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 소셜 로그인 흐름 조율.
 *
 * <p><b>이 클래스에 {@code @Transactional} 이 없는 것은 의도적이다.</b>
 * skills/db/transaction-transaction-locking.md 규칙 3:
 * "트랜잭션 안에서 외부 호출·대기를 금지한다: 외부 API 호출을 트랜잭션 경계 안에서 하지 않는다:
 * 그동안 커넥션을 붙잡아 풀을 고갈시킨다"
 *
 * <p>따라서 순서는:
 * <ol>
 *   <li>소셜 제공자 검증 (외부 HTTP — 트랜잭션 <b>밖</b>)
 *   <li>{@link UserAccountService} 위임 (DB 작업 — 트랜잭션 <b>안</b>)
 * </ol>
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final Map<SocialProvider, SocialAccountVerifier> verifiers = new EnumMap<>(SocialProvider.class);
    private final UserAccountService userAccountService;

    public AuthService(List<SocialAccountVerifier> verifierList, UserAccountService userAccountService) {
        verifierList.forEach(v -> verifiers.put(v.provider(), v));
        this.userAccountService = userAccountService;
    }

    /**
     * 소셜 로그인 (POST /api/v1/auth/social/{google,kakao}/login).
     *
     * @param provider 제공자
     * @param token    Google=idToken, Kakao=accessToken (1_spack.md 요청 본문)
     */
    public TokenPair login(SocialProvider provider, String token) {
        SocialAccountVerifier verifier = verifiers.get(provider);
        if (verifier == null) {
            log.error("검증기가 등록되지 않은 제공자: {}", provider);
            throw new BusinessException(ErrorCode.SOCIAL_SERVICE_ERROR);
        }

        // 1) 외부 호출 — 트랜잭션 밖 (규칙 3)
        SocialAccount account = verifier.verify(token);

        // 2) DB 작업 — 트랜잭션 안
        TokenPair pair = userAccountService.completeSocialLogin(provider, account);
        log.info("로그인 성공: userId={}, provider={}", pair.userId(), provider);
        return pair;
    }

    /**
     * 리프레시 토큰으로 액세스 토큰 재발급 (회전).
     *
     * <p>skills/security/jwt-jwt-refresh-rotation.md 규칙 1~3
     */
    public TokenPair refresh(String refreshToken) {
        return userAccountService.rotate(refreshToken);
    }
}
