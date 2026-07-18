package com.petcare.sitter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * SVC-09 시터 관리 서비스
 *
 * <p>책임 Aggregate: Sitter (AGG-10), Review
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 *
 * <p>담당 API (Phase 4 범위):
 * <ul>
 *   <li>GET /api/v1/sitters — 시터 검색 (익명 허용)
 *   <li>GET /api/v1/sitters/{sitterId} — 시터 프로필 조회 (익명 허용)
 * </ul>
 * (등록/심사/후기 API 는 Phase 5 이후)
 */
@SpringBootApplication
// common.error(전역 예외 처리)만 스캔한다.
// common.security(ResourceSecurityConfig=모두 인증)는 스캔하지 않는다 — 이 서비스는
// 익명 검색/프로필이 있어 자체 SitterSecurityConfig 를 쓴다. (JwtAccessTokenFilter 클래스는 직접 사용)
@ComponentScan(basePackages = {"com.petcare.sitter", "com.petcare.common.error"})
public class SitterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SitterApplication.class, args);
    }
}
