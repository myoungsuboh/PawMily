package com.petcare.userauth.service.social;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.domain.SocialProvider;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Google ID token 검증 (POST /api/v1/auth/social/google/login).
 *
 * <p>검증 내용 — {@link GoogleIdTokenVerifier} 가 수행:
 * <ul>
 *   <li>서명: Google 공개키(JWKS)로 검증. 라이브러리가 키를 캐시·갱신한다
 *   <li>issuer: accounts.google.com
 *   <li>audience: 우리 클라이언트 ID — 다른 앱용으로 발급된 토큰을 거부하는 핵심 검사
 *   <li>만료: exp
 * </ul>
 *
 * <p>audience 검사가 없으면 아무 Google 앱의 토큰으로도 로그인이 뚫린다.
 * 따라서 GOOGLE_CLIENT_ID 는 필수 설정이다.
 *
 * <p>skills/security/spring-security-security-backend.md 규칙 4:
 * "외부 시스템 연동은 OAuth 2.0 과 TLS 통신을 강제한다" — Google 엔드포인트는 HTTPS.
 */
@Component
@Profile("!local-stub-social")
public class GoogleTokenVerifier implements SocialAccountVerifier {

    private static final Logger log = LoggerFactory.getLogger(GoogleTokenVerifier.class);

    private final GoogleIdTokenVerifier verifier;

    public GoogleTokenVerifier(@Value("${petcare.social.google.client-id}") String clientId) {
        if (clientId == null || clientId.isBlank() || clientId.startsWith("your-")) {
            throw new IllegalStateException(
                    "GOOGLE_CLIENT_ID 가 설정되지 않았습니다. Google 로그인을 쓰려면 실제 클라이언트 ID 가 필요합니다. "
                            + "(audience 검사가 없으면 타 앱 토큰으로 로그인이 뚫립니다)");
        }
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(List.of(clientId))
                .build();
    }

    @Override
    public SocialProvider provider() {
        return SocialProvider.GOOGLE;
    }

    @Override
    public SocialAccount verify(String idToken) {
        GoogleIdToken parsed;
        try {
            parsed = verifier.verify(idToken);
        } catch (GeneralSecurityException | IOException e) {
            // 네트워크/키 조회 실패 = 우리 쪽 또는 Google 쪽 문제 → 500 SOCIAL_SERVICE_ERROR
            log.error("Google 토큰 검증 중 오류", e);
            throw new BusinessException(ErrorCode.SOCIAL_SERVICE_ERROR, e);
        } catch (IllegalArgumentException e) {
            // JWT 형식 자체가 깨진 경우 → 400 INVALID_TOKEN
            log.warn("Google 토큰 형식 오류");
            throw new BusinessException(ErrorCode.INVALID_TOKEN, e);
        }

        // verify() 는 서명/발급자/audience/만료 중 하나라도 어긋나면 null 을 준다 → 400
        if (parsed == null) {
            log.warn("Google 토큰 검증 실패 (서명/audience/만료)");
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        GoogleIdToken.Payload payload = parsed.getPayload();
        String email = payload.getEmail();
        if (email == null || email.isBlank()) {
            // User.email 은 필수이자 유니크 키 (2_ddd.md AGG-09 'email is unique')
            log.warn("Google 토큰에 이메일이 없습니다");
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        return new SocialAccount(payload.getSubject(), email);
    }
}
