package com.petcare.sitter.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.JwtAccessTokenFilter;
import com.petcare.common.security.ResourceSecurityConfig;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * 시터 관리 서비스 보안 — 검색·프로필 조회는 🌐 익명 허용.
 *
 * <p>공통 ResourceSecurityConfig("모든 요청 인증 필요")를 쓰지 않고 자체 정의한다.
 * 1_spack.md 상 GET /sitters, GET /sitters/{id} 는 익명 허용이기 때문이다.
 * (이 서비스는 com.petcare.common.security 를 컴포넌트 스캔하지 않는다 — SitterApplication 참조)
 *
 * <p>JWT 검증 필터·CORS·에러 포맷은 common 을 재사용한다.
 * <p>skills/security/spring-security-security-backend.md 규칙 1(필터 검증), 규칙 2(CORS 명시).
 */
@Configuration
@EnableWebSecurity
public class SitterSecurityConfig {

    private final List<String> allowedOrigins;
    private final String jwtSecret;

    public SitterSecurityConfig(
            @Value("${petcare.cors.allowed-origins}") List<String> allowedOrigins,
            @Value("${petcare.jwt.secret}") String jwtSecret) {
        if (allowedOrigins.stream().anyMatch(o -> o.contains("*"))) {
            throw new IllegalStateException(
                    "CORS 허용 출처에 와일드카드를 쓸 수 없습니다 (spring-security 규칙 2). 현재: " + allowedOrigins);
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
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 1_spack.md: 시터 검색·프로필 조회는 익명 허용
                        .requestMatchers(HttpMethod.GET, "/api/v1/sitters", "/api/v1/sitters/*").permitAll()
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/actuator/**").denyAll()
                        // 그 외(향후 등록/심사/후기 등)는 인증 필요
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                ResourceSecurityConfig.writeError(res, objectMapper, ErrorCode.AUTH_REQUIRED))
                        .accessDeniedHandler((req, res, ex) ->
                                ResourceSecurityConfig.writeError(res, objectMapper, ErrorCode.FORBIDDEN_OWNER)))
                .addFilterBefore(jwtAccessTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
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
