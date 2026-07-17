package com.petcare.userauth.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * JWT 설정. 값은 환경변수로 런타임 주입된다
 * (skills/security/env-secrets-management.md 규칙 1 — 시크릿은 밖에 두고 주입받는다).
 *
 * <p>{@code @Validated} 로 시작 시점에 누락/약한 값을 잡는다
 * (규칙 3 — "시작 시 누락을 검증(fail-fast)").
 *
 * @param secret            서명 키. HS256 안전성을 위해 최소 32바이트
 * @param accessTtlSeconds  액세스 토큰 TTL — 규칙 6: 짧게(15~30분)
 * @param refreshTtlSeconds 리프레시 토큰 TTL — 규칙 6: 적당히(7~14일)
 */
@Validated
@ConfigurationProperties(prefix = "petcare.jwt")
public record JwtProperties(
        @NotBlank @Size(min = 32, message = "JWT_SECRET 은 최소 32바이트여야 합니다 (HS256)")
        String secret,

        @Min(value = 900, message = "액세스 토큰 TTL 은 15분 이상이어야 합니다")
        long accessTtlSeconds,

        @Min(value = 604800, message = "리프레시 토큰 TTL 은 7일 이상이어야 합니다")
        long refreshTtlSeconds) {

    /**
     * 액세스 토큰 TTL 상한 검증 — 규칙 6 "액세스 토큰은 짧게(15~30분)".
     * 30분을 넘기면 탈취 시 피해 시간이 길어진다.
     */
    public JwtProperties {
        if (accessTtlSeconds > 1800) {
            throw new IllegalStateException(
                    "액세스 토큰 TTL 은 30분(1800초) 이하여야 합니다. 현재: " + accessTtlSeconds
                            + " (skills/security/jwt-jwt-refresh-rotation.md 규칙 6)");
        }
        if (refreshTtlSeconds > 1209600) {
            throw new IllegalStateException(
                    "리프레시 토큰 TTL 은 14일(1209600초) 이하여야 합니다. 현재: " + refreshTtlSeconds
                            + " (skills/security/jwt-jwt-refresh-rotation.md 규칙 6)");
        }
    }
}
