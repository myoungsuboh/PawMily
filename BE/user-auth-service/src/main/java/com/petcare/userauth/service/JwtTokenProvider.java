package com.petcare.userauth.service;

import com.petcare.userauth.config.JwtProperties;
import com.petcare.userauth.domain.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

/**
 * JWT 액세스 토큰 발급/검증 + 리프레시 토큰 생성/해싱.
 *
 * <p>skills/security/jwt-jwt-refresh-rotation.md
 * <p>skills/security/spring-security-security-backend.md 규칙 1
 */
@Component
public class JwtTokenProvider {

    private static final String CLAIM_ROLE = "role";
    /** 리프레시 토큰 엔트로피 — 256비트. */
    private static final int REFRESH_TOKEN_BYTES = 32;

    private final JwtProperties properties;
    private final SecretKey signingKey;
    private final SecureRandom secureRandom = new SecureRandom();
    /** skills/backEnd/testing-junit-mockito.md 규칙 5: 시간 의존 코드는 Clock 을 주입해 결정적으로 테스트한다. */
    private final Clock clock;

    public JwtTokenProvider(JwtProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.signingKey = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 액세스 토큰 발급.
     *
     * <p>클라이언트는 이 토큰을 메모리에만 보관한다 (규칙 5 — localStorage 금지).
     * 서버는 저장하지 않는다 (stateless).
     */
    public String issueAccessToken(UUID userId, UserRole role) {
        Instant now = clock.instant();
        return Jwts.builder()
                .subject(userId.toString())
                .claim(CLAIM_ROLE, role.value())
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(now.plusSeconds(properties.accessTtlSeconds())))
                .signWith(signingKey)
                .compact();
    }

    /**
     * 리프레시 토큰 원문 생성 (URL-safe base64, 256비트 난수).
     *
     * <p>이 값은 클라이언트에만 전달되고, 서버에는 {@link #hashRefreshToken} 결과만 저장된다 (규칙 4).
     */
    public String generateRefreshToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * 리프레시 토큰 → SHA-256 hex(64).
     *
     * <p>규칙 4: "리프레시 토큰 원문이 아니라 해시(예: SHA-256)만 서버에 저장한다:
     * DB가 유출돼도 토큰을 그대로 쓸 수 없다"
     *
     * <p>단순 해시로 충분한 이유: 토큰은 256비트 난수라 사전 공격 대상이 아니다
     * (사람이 고른 비밀번호가 아니므로 bcrypt/salt 가 필요 없다).
     */
    public String hashRefreshToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (java.security.NoSuchAlgorithmException e) {
            // SHA-256 은 모든 JVM 이 반드시 제공한다 — 여기 오면 런타임이 깨진 것
            throw new IllegalStateException("SHA-256 을 사용할 수 없습니다", e);
        }
    }

    /**
     * 액세스 토큰 검증 후 클레임 반환. 서명 불일치·만료 시 empty.
     *
     * <p>skills/security/spring-security-security-backend.md 규칙 1:
     * "JwtAuthenticationFilter 에서 토큰을 검증한다"
     */
    public Optional<Claims> parseAccessToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    // 만료(exp) 판정도 주입된 Clock 을 쓰게 한다.
                    // 지정하지 않으면 jjwt 가 시스템 시계를 쓰므로 발급과 검증의 시간 소스가 어긋나고,
                    // 만료 동작을 테스트로 검증할 수 없게 된다
                    // (skills/backEnd/testing-junit-mockito.md 규칙 5).
                    .clock(() -> java.util.Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(claims);
        } catch (JwtException | IllegalArgumentException e) {
            // 위조/만료 토큰은 정상적인 실패 경로 — 스택 트레이스를 남기지 않는다
            return Optional.empty();
        }
    }

    public Duration accessTtl() {
        return Duration.ofSeconds(properties.accessTtlSeconds());
    }

    public Duration refreshTtl() {
        return Duration.ofSeconds(properties.refreshTtlSeconds());
    }
}
