package com.petcare.userauth.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petcare.common.api.ApiError;
import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.security.JwtAuthenticationFilter;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Spring Security 설정.
 *
 * <p>skills/security/spring-security-security-backend.md
 * <ul>
 *   <li>규칙 1: JwtAuthenticationFilter 에서 토큰 검증
 *   <li>규칙 2: CORS 허용 출처를 <b>명시</b>하고 와일드카드 금지
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * CORS 허용 출처. 환경변수로 주입하며 기본값은 로컬 개발 서버뿐이다.
     * 규칙 2 에 따라 "*" 는 절대 쓰지 않는다.
     */
    private final List<String> allowedOrigins;

    public SecurityConfig(@Value("${petcare.cors.allowed-origins}") List<String> allowedOrigins) {
        if (allowedOrigins.stream().anyMatch(o -> o.contains("*"))) {
            // fail-fast — 와일드카드가 설정에 섞이면 기동을 막는다
            throw new IllegalStateException(
                    "CORS 허용 출처에 와일드카드를 쓸 수 없습니다 "
                            + "(skills/security/spring-security-security-backend.md 규칙 2). 현재: " + allowedOrigins);
        }
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http, JwtAuthenticationFilter jwtFilter, ObjectMapper objectMapper) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // JWT 기반 무상태 API — CSRF 토큰이 필요한 세션/쿠키 인증을 쓰지 않는다
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 1_spack.md: 로그인 API 는 🌐 익명 허용
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/social/google/login",
                                "/api/v1/auth/social/kakao/login",
                                "/api/v1/auth/token/refresh").permitAll()
                        // 헬스체크 (3_architecture.md 구현 체크리스트)
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        // 그 외 actuator 는 노출하지 않는다 (운영 정보 유출 방지)
                        .requestMatchers("/actuator/**").denyAll()
                        // 나머지는 인증 필요 — 1_spack.md 의 🔒 표기
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        // 인증 실패 시 스펙의 401 AUTH_REQUIRED 포맷으로 응답
                        .authenticationEntryPoint((request, response, ex) ->
                                writeError(response, objectMapper, ErrorCode.AUTH_REQUIRED))
                        // 인가 실패 시 403
                        .accessDeniedHandler((request, response, ex) ->
                                writeError(response, objectMapper, ErrorCode.FORBIDDEN_OWNER)))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** 인증/인가 실패를 공통 ApiResponse 포맷으로 직렬화 — 컨트롤러 응답과 모양을 맞춘다. */
    private void writeError(
            jakarta.servlet.http.HttpServletResponse response, ObjectMapper objectMapper, ErrorCode code)
            throws java.io.IOException {
        response.setStatus(code.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(
                response.getWriter(),
                ApiResponse.fail(ApiError.of(code.name(), code.message())));
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 규칙 2: 와일드카드 금지 — 명시된 출처만
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
