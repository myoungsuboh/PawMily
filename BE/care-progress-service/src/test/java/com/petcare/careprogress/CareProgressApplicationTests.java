package com.petcare.careprogress;

import org.junit.jupiter.api.Test;

/**
 * SVC-06 돌봄 진행 서비스 — 골격 스모크 테스트.
 *
 * <p>Phase 1 단계에서는 DB/Redis 가 없는 CI 에서도 통과해야 하므로
 * 컨텍스트 로드(@SpringBootTest) 대신 부트스트랩 클래스 존재만 검증한다.
 * 실제 컨텍스트/통합 테스트는 각 기능 Phase 의 Verify 에서 추가한다.
 */
class CareProgressApplicationTests {

    @Test
    void applicationClassIsPresent() {
        org.junit.jupiter.api.Assertions.assertNotNull(CareProgressApplication.class);
    }
}