package com.petcare.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Bearer 액세스 토큰 검증 필터 — 리소스 서비스용 (사용자 인증 서비스 외 8개).
 *
 * <p>skills/security/spring-security-security-backend.md 규칙 1:
 * "인증은 JWT 토큰 기반으로 하고 JwtAuthenticationFilter 에서 토큰을 검증한다"
 *
 * <p>3_architecture.md §4 Connection Map: 프론트엔드 → 모든 백엔드의 인증은 {@code bearer}.
 * 각 서비스가 같은 JWT_SECRET 으로 서명을 검증한다 (토큰 발급은 사용자 인증 서비스만 한다).
 */
public class JwtAccessTokenFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAccessTokenFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final SecretKey signingKey;

    public JwtAccessTokenFilter(String secret) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            // fail-fast — 약한 키로 조용히 뜨면 서명 검증이 무의미해진다
            throw new IllegalStateException("JWT_SECRET 은 최소 32바이트여야 합니다 (HS256)");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 토큰이 없거나 유효하지 않아도 여기서 401 을 쓰지 않는다 —
        // 익명 허용 엔드포인트가 있으므로 접근 거부는 인가 규칙이 판단한다.
        extractToken(request).flatMap(this::parse).ifPresent(this::authenticate);
        filterChain.doFilter(request, response);
    }

    private Optional<String> extractToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return Optional.empty();
        }
        String token = header.substring(BEARER_PREFIX.length()).trim();
        return token.isEmpty() ? Optional.empty() : Optional.of(token);
    }

    private Optional<Claims> parse(String token) {
        try {
            return Optional.of(Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload());
        } catch (JwtException | IllegalArgumentException e) {
            // 위조/만료는 정상적인 실패 경로 — 스택 트레이스를 남기지 않는다
            return Optional.empty();
        }
    }

    private void authenticate(Claims claims) {
        try {
            UUID userId = UUID.fromString(claims.getSubject());
            String role = claims.get("role", String.class);
            if (role == null) {
                return;
            }
            AuthenticatedUser principal = new AuthenticatedUser(userId, role);
            var authentication = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    // Spring Security 권한 규약: ROLE_ 접두사 + 대문자
                    List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase())));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (IllegalArgumentException e) {
            log.warn("액세스 토큰 클레임이 유효하지 않습니다: {}", e.getMessage());
        }
    }
}
