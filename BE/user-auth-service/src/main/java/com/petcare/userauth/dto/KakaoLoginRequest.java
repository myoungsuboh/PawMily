package com.petcare.userauth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * POST /api/v1/auth/social/kakao/login 요청 본문.
 *
 * <p>1_spack.md: {@code | accessToken | string | O | | Kakao 액세스 토큰 |}
 */
public record KakaoLoginRequest(
        @NotBlank(message = "accessToken 은 필수입니다")
        String accessToken) {}
