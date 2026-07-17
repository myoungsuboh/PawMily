package com.petcare.userauth.controller;

import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.domain.SocialProvider;
import com.petcare.userauth.dto.GoogleLoginRequest;
import com.petcare.userauth.dto.KakaoLoginRequest;
import com.petcare.userauth.dto.LoginResponse;
import com.petcare.userauth.dto.RefreshRequest;
import com.petcare.userauth.service.AuthService;
import com.petcare.userauth.service.TokenPair;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 인증 API — SVC-08 사용자 인증 서비스.
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2:
 * "컨트롤러는 입력 검증·호출·응답 변환만" — 비즈니스 로직은 Service 에 있다.
 *
 * <p>배치 근거: _workspace/decisions.md DEC-02 — 이 API 들은 User 애그리거트(AGG-09)를 다루므로
 * 이를 소유한 사용자 인증 서비스에 둔다.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenCookie refreshTokenCookie;

    public AuthController(AuthService authService, RefreshTokenCookie refreshTokenCookie) {
        this.authService = authService;
        this.refreshTokenCookie = refreshTokenCookie;
    }

    /** POST /api/v1/auth/social/google/login — 소셜 로그인 (Google). 익명 허용. */
    @PostMapping("/social/google/login")
    public ResponseEntity<ApiResponse<LoginResponse>> googleLogin(
            @Valid @RequestBody GoogleLoginRequest request) {
        return respondWithTokens(authService.login(SocialProvider.GOOGLE, request.idToken()));
    }

    /** POST /api/v1/auth/social/kakao/login — 소셜 로그인 (Kakao). 익명 허용. */
    @PostMapping("/social/kakao/login")
    public ResponseEntity<ApiResponse<LoginResponse>> kakaoLogin(
            @Valid @RequestBody KakaoLoginRequest request) {
        return respondWithTokens(authService.login(SocialProvider.KAKAO, request.accessToken()));
    }

    /**
     * POST /api/v1/auth/token/refresh — 리프레시 토큰 회전.
     *
     * <p>스펙의 35개 API 에는 없지만 orchestrator Task 2.1 의 "갱신 로직"과
     * FE http-client 규칙 3(401 시 1회 갱신 후 재시도)이 요구한다 → DEC-05.
     *
     * <p>토큰은 <b>HttpOnly 쿠키 우선</b>으로 읽는다 (jwt-refresh-rotation 규칙 5 — 웹 클라이언트).
     * 쿠키가 없으면 본문에서 읽는다 (쿠키를 못 쓰는 클라이언트용).
     */
    @PostMapping("/token/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(
            @RequestBody(required = false) RefreshRequest request, HttpServletRequest httpRequest) {

        String token = readCookie(httpRequest)
                .or(() -> Optional.ofNullable(request).map(RefreshRequest::refreshToken))
                .filter(t -> !t.isBlank())
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_REQUIRED));

        return respondWithTokens(authService.refresh(token));
    }

    /** 토큰 쌍을 본문 + HttpOnly 쿠키로 함께 내려준다. */
    private ResponseEntity<ApiResponse<LoginResponse>> respondWithTokens(TokenPair pair) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.create(pair.refreshToken()).toString())
                .body(ApiResponse.ok(LoginResponse.from(pair)));
    }

    private Optional<String> readCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        return Arrays.stream(request.getCookies())
                .filter(c -> RefreshTokenCookie.NAME.equals(c.getName()))
                .map(jakarta.servlet.http.Cookie::getValue)
                .findFirst();
    }
}
