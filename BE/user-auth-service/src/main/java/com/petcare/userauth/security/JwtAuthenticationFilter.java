package com.petcare.userauth.security;

import com.petcare.userauth.domain.UserRole;
import com.petcare.userauth.service.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Bearer 액세스 토큰 검증 필터.
 *
 * <p>skills/security/spring-security-security-backend.md 규칙 1:
 * "인증은 JWT 토큰 기반으로 하고 JwtAuthenticationFilter 에서 토큰을 검증한다"
 *
 * <p>3_architecture.md §4 Connection Map: 프론트엔드 → 백엔드 인증은 {@code bearer}.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 토큰이 없거나 유효하지 않으면 인증 없이 통과시킨다.
        // 접근 거부는 SecurityFilterChain 의 인가 규칙이 판단한다 —
        // 여기서 401 을 직접 쓰면 익명 허용 엔드포인트(로그인 API)까지 막힌다.
        extractToken(request)
                .flatMap(jwtTokenProvider::parseAccessToken)
                .ifPresent(claims -> authenticate(claims, request));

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

    private void authenticate(Claims claims, HttpServletRequest request) {
        try {
            UUID userId = UUID.fromString(claims.getSubject());
            UserRole role = UserRole.from(claims.get("role", String.class));
            AuthenticatedUser principal = new AuthenticatedUser(userId, role);

            var authentication = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    // Spring Security 권한 규약: ROLE_ 접두사 + 대문자
                    List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (IllegalArgumentException e) {
            // 서명은 유효하지만 클레임 내용이 이상한 경우 (예: 알 수 없는 role)
            // 인증하지 않고 넘긴다 — 인가 규칙이 거부할 것이다.
            log.warn("액세스 토큰 클레임이 유효하지 않습니다: {}", e.getMessage());
        }
    }
}
