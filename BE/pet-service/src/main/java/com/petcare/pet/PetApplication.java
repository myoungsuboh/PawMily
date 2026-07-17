package com.petcare.pet;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * SVC-10 펫 관리 서비스
 *
 * <p>책임 Aggregate: Pet (AGG-08)
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 *
 * <p>담당 API:
 * <ul>
 *   <li>POST  /api/v1/pets — 펫 프로필 등록 (DEC-02 기준 배치)
 *   <li>PATCH /api/v1/pets/{petId} — 펫 프로필 수정 (DEC-02)
 *   <li>GET   /api/v1/pets?ownerId= — 마이 펫 목록 (DEC-09, 스펙 외 조회 보강)
 *   <li>GET   /api/v1/users/{userId}/dashboard/owner — 보호자 대시보드 (문서 일치 — 충돌 J)
 *   <li>GET   /api/v1/users/{userId}/dashboard/sitter — 시터 대시보드 (문서 일치 — 충돌 J)
 * </ul>
 */
@SpringBootApplication
// common.error(전역 예외 처리) + common.security(JWT 필터·CORS) 를 함께 스캔
@ComponentScan(basePackages = {"com.petcare.pet", "com.petcare.common.error", "com.petcare.common.security"})
public class PetApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetApplication.class, args);
    }

    /**
     * skills/backEnd/testing-junit-mockito.md 규칙 5: 시간 의존 코드는 Clock 을 주입해 결정적으로 테스트한다.
     * UTC 고정 — 스펙의 datetime 이 모두 UTC 기준이고 DB 도 TIMESTAMPTZ 다.
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
