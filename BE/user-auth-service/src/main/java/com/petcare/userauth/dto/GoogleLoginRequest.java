package com.petcare.userauth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * POST /api/v1/auth/social/google/login 요청 본문.
 *
 * <p>1_spack.md: {@code | idToken | string | O | | Google 인증 토큰 |}
 *
 * <p>검증은 skills/backEnd/validation-validation-bean.md 에 따라 Bean Validation 으로 선언한다.
 */
public record GoogleLoginRequest(
        @NotBlank(message = "idToken 은 필수입니다")
        String idToken) {}
