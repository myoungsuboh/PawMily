package com.petcare.userauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

/**
 * SVC-08 사용자 인증 서비스
 *
 * <p>책임 Aggregate: User (AGG-09), AuthToken
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 *
 * <p>담당 API (_workspace/decisions.md DEC-02 기준 배치):
 * <ul>
 *   <li>POST /api/v1/auth/social/google/login — 소셜 로그인 (Google)
 *   <li>POST /api/v1/auth/social/kakao/login — 소셜 로그인 (Kakao)
 *   <li>PUT  /api/v1/users/{userId}/role — 사용자 역할 선택
 *   <li>POST /api/v1/auth/token/refresh — 토큰 회전 (DEC-05, 스펙 외)
 * </ul>
 */
@SpringBootApplication
// com.petcare.common 의 GlobalExceptionHandler 를 스캔 대상에 포함
@ComponentScan(basePackages = {"com.petcare.userauth", "com.petcare.common"})
@ConfigurationPropertiesScan
public class UserAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserAuthApplication.class, args);
    }
}
