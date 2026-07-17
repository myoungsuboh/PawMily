package com.petcare.userauth.service.social;

import com.petcare.userauth.domain.SocialProvider;

/**
 * 소셜 제공자 토큰 검증.
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 5:
 * "외부 의존성(DB·외부 API·파일)은 인터페이스 뒤로 추상화해 도메인 로직이 구현에 묶이지 않게 한다"
 *
 * <p>3_architecture.md SVC-08 External Dependencies: Google OAuth, Kakao OAuth
 */
public interface SocialAccountVerifier {

    /** 이 검증기가 담당하는 제공자. */
    SocialProvider provider();

    /**
     * 클라이언트가 보내온 제공자 토큰을 검증하고 계정 정보를 돌려준다.
     *
     * @param token Google 은 idToken, Kakao 는 accessToken (1_spack.md 요청 본문 정의)
     * @throws com.petcare.common.error.BusinessException
     *         INVALID_TOKEN — 유효하지 않은 토큰 (400)
     *         SOCIAL_SERVICE_ERROR — 제공자 서비스 오류 (500)
     */
    SocialAccount verify(String token);
}
