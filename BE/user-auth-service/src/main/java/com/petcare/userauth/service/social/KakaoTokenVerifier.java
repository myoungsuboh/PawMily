package com.petcare.userauth.service.social;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.domain.SocialProvider;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Kakao 액세스 토큰 검증 (POST /api/v1/auth/social/kakao/login).
 *
 * <p>Google 과 달리 Kakao 액세스 토큰은 자체 검증이 불가능한 불투명(opaque) 토큰이므로,
 * Kakao 사용자 정보 API 를 호출해 유효성을 확인한다. 401 이 오면 유효하지 않은 토큰이다.
 *
 * <p>skills/security/spring-security-security-backend.md 규칙 4:
 * "외부 시스템 연동은 OAuth 2.0 과 TLS 통신을 강제한다" — kapi.kakao.com 은 HTTPS 전용.
 *
 * <p>skills/db/transaction-transaction-locking.md 규칙 3 에 따라 이 외부 호출은
 * 트랜잭션 경계 밖에서 수행된다 (AuthService 참조).
 */
@Component
@Profile("!local-stub-social")
public class KakaoTokenVerifier implements SocialAccountVerifier {

    private static final Logger log = LoggerFactory.getLogger(KakaoTokenVerifier.class);

    private final RestClient restClient;

    public KakaoTokenVerifier(@Value("${petcare.social.kakao.user-info-uri}") String userInfoUri) {
        // 타임아웃을 명시하지 않으면 외부 장애 시 스레드가 무한 대기한다
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(userInfoUri)
                .requestFactory(factory)
                .build();
    }

    @Override
    public SocialProvider provider() {
        return SocialProvider.KAKAO;
    }

    @Override
    public SocialAccount verify(String accessToken) {
        KakaoUserResponse response;
        try {
            response = restClient.get()
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    // 401/400 = 토큰이 유효하지 않음 → 400 INVALID_TOKEN
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.warn("Kakao 토큰 검증 실패: status={}", res.getStatusCode());
                        throw new BusinessException(ErrorCode.INVALID_TOKEN);
                    })
                    // 5xx = Kakao 장애 → 500 SOCIAL_SERVICE_ERROR
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        log.error("Kakao 서비스 오류: status={}", res.getStatusCode());
                        throw new BusinessException(ErrorCode.SOCIAL_SERVICE_ERROR);
                    })
                    .body(KakaoUserResponse.class);
        } catch (BusinessException e) {
            throw e;
        } catch (ResourceAccessException e) {
            // 타임아웃/네트워크 단절 → 500
            log.error("Kakao 연결 실패", e);
            throw new BusinessException(ErrorCode.SOCIAL_SERVICE_ERROR, e);
        }

        if (response == null || response.id() == null) {
            log.warn("Kakao 응답에 사용자 ID 가 없습니다");
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        String email = response.kakaoAccount() == null ? null : response.kakaoAccount().email();
        if (email == null || email.isBlank()) {
            // 카카오는 사용자가 이메일 제공에 동의하지 않으면 email 을 주지 않는다.
            // User.email 은 필수·유니크(2_ddd AGG-09)이므로 진행할 수 없다.
            log.warn("Kakao 계정에 이메일 동의가 없습니다");
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        return new SocialAccount(String.valueOf(response.id()), email);
    }

    /** Kakao /v2/user/me 응답 중 필요한 필드만. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record KakaoUserResponse(
            Long id,
            @JsonProperty("kakao_account") KakaoAccount kakaoAccount) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        private record KakaoAccount(String email) {}
    }
}
