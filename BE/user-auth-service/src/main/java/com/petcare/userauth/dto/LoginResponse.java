package com.petcare.userauth.dto;

import com.petcare.userauth.service.TokenPair;
import java.util.UUID;

/**
 * 소셜 로그인 응답 본문 (200 OK).
 *
 * <p>1_spack.md 응답 본문 정의 그대로:
 * <pre>{"userId": "uuid-user", "accessToken": "jwt_access_token", "refreshToken": "jwt_refresh_token"}</pre>
 *
 * <p>실제 전송 시에는 {@code ApiResponse} 로 감싸지며
 * (skills/backEnd/RestController-spring-boot-rest.md 규칙 5),
 * FE 인터셉터가 {@code data} 를 벗겨내므로 화면 코드가 보는 모양은 위와 동일하다
 * (skills/frontEnd/http-client-api-standard.md 규칙 4).
 */
public record LoginResponse(UUID userId, String accessToken, String refreshToken) {

    public static LoginResponse from(TokenPair pair) {
        return new LoginResponse(pair.userId(), pair.accessToken(), pair.refreshToken());
    }
}
