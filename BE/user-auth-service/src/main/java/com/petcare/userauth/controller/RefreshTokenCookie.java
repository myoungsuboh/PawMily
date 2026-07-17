package com.petcare.userauth.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * 리프레시 토큰 쿠키 발급/삭제.
 *
 * <p>skills/security/jwt-jwt-refresh-rotation.md 규칙 5:
 * "액세스 토큰은 메모리에, 리프레시 토큰은 <b>HttpOnly 쿠키</b> 또는 OS 보안 저장소에 둔다.
 * localStorage는 금지한다."
 * <p>skills/frontEnd/routing-routing-auth.md 규칙 3:
 * "재인증은 서버측 비밀(예: httpOnly 쿠키의 갱신 토큰)으로 재발급받는다"
 *
 * <p>JS 는 HttpOnly 쿠키를 만들 수 없으므로 서버가 Set-Cookie 로 내려준다.
 * 로그인 응답 본문에도 refreshToken 이 그대로 포함되는데(1_spack.md 응답 정의), 이는
 * 쿠키를 쓸 수 없는 클라이언트(네이티브 앱 등)를 위한 것이다. 웹은 쿠키를 쓰고 본문 값은 버린다.
 */
@Component
public class RefreshTokenCookie {

    /** 쿠키 이름. */
    public static final String NAME = "petcare_refresh_token";

    /** 갱신 엔드포인트에만 전송되도록 경로를 좁힌다 — 다른 요청에 실려 새어나가지 않게. */
    private static final String PATH = "/api/v1/auth/token";

    private final boolean secure;
    private final long maxAgeSeconds;

    public RefreshTokenCookie(
            // 로컬 개발은 http 라 Secure 를 끄고, 운영은 반드시 켠다 (POL-19: 모든 전송에 HTTPS)
            @Value("${petcare.cookie.secure:false}") boolean secure,
            @Value("${JWT_REFRESH_TOKEN_TTL_SECONDS:1209600}") long maxAgeSeconds) {
        this.secure = secure;
        this.maxAgeSeconds = maxAgeSeconds;
    }

    /** 회전된 새 리프레시 토큰을 쿠키로 내려준다. */
    public ResponseCookie create(String refreshToken) {
        return ResponseCookie.from(NAME, refreshToken)
                // XSS 로 탈취되지 않도록 JS 접근 차단 (규칙 5의 핵심)
                .httpOnly(true)
                .secure(secure)
                // Lax: 외부 사이트에서 넘어오는 요청에는 쿠키를 싣지 않아 CSRF 표면을 줄인다
                .sameSite("Lax")
                .path(PATH)
                .maxAge(maxAgeSeconds)
                .build();
    }

    /** 로그아웃/폐기 시 쿠키 제거. */
    public ResponseCookie clear() {
        return ResponseCookie.from(NAME, "")
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path(PATH)
                .maxAge(0)
                .build();
    }
}
