package com.petcare.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petcare.common.api.ApiError;
import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
 * 리소스 서비스 공통 보안 설정 (사용자 인증 서비스 외 8개가 공유).
 *
 * <p>skills/security/spring-security-security-backend.md
 * 규칙 1 (JWT 필터에서 검증) · 규칙 2 (CORS 출처 명시, 와일드카드 금지)
 *
 * <p>익명 허용 엔드포인트가 있는 서비스는 이 설정을 그대로 쓰지 않고 각자 정의한다
 * (예: 시터 검색 `GET /sitters` 는 1_spack.md 상 🌐 익명 허용).
 */
@Configuration
@EnableWebSecurity
public class ResourceSecurityConfig {

    private final List<String> allowedOrigins;
    private final String jwtSecret;

    public ResourceSecurityConfig(
            @Value("${petcare.cors.allowed-origins}") List<String> allowedOrigins,
            @Value("${petcare.jwt.secret}") String jwtSecret) {
        if (allowedOrigins.stream().anyMatch(o -> o.contains("*"))) {
            throw new IllegalStateException(
                    "CORS 허용 출처에 와일드카드를 쓸 수 없습니다 "
                            + "(skills/security/spring-security-security-backend.md 규칙 2). 현재: " + allowedOrigins);
        }
        this.allowedOrigins = allowedOrigins;
        this.jwtSecret = jwtSecret;
    }

    @Bean
    public JwtAccessTokenFilter jwtAccessTokenFilter() {
        return new JwtAccessTokenFilter(jwtSecret);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // JWT 무상태 API — 세션/쿠키 인증을 쓰지 않으므로 CSRF 토큰이 불필요
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        // 그 외 actuator 는 노출하지 않는다 (운영 정보 유출 방지)
                        .requestMatchers("/actuator/**").denyAll()
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                writeError(res, objectMapper, ErrorCode.AUTH_REQUIRED))
                        .accessDeniedHandler((req, res, ex) ->
                                writeError(res, objectMapper, ErrorCode.FORBIDDEN_OWNER)))
                .addFilterBefore(jwtAccessTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 인증/인가 실패도 공통 ApiResponse 포맷으로 — 컨트롤러 응답과 모양을 맞춘다.
     *
     * <p>익명 엔드포인트가 있는 서비스(예: 시터 검색)가 자체 SecurityFilterChain 에서 재사용한다.
     */
    public static void writeError(HttpServletResponse response, ObjectMapper objectMapper, ErrorCode code)
            throws IOException {
        response.setStatus(code.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), ApiResponse.fail(ApiError.of(code.name(), code.message())));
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
