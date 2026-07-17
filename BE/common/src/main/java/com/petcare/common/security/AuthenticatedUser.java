package com.petcare.common.security;

import java.util.UUID;

/**
 * 검증된 액세스 토큰에서 뽑아낸 요청 주체.
 *
 * <p>{@code @AuthenticationPrincipal} 로 컨트롤러에 주입되어 소유권 검사에 쓰인다
 * (예: 1_spack.md 의 {@code Pet.ownerId == requester.userId}).
 *
 * <p>9개 서비스가 같은 JWT 를 검증하므로 공통 모듈에 둔다.
 *
 * @param userId 사용자 식별자 (JWT sub)
 * @param role   사용자 역할 (JWT role 클레임) — 소문자 wire value (1_spack.md ENT-18)
 */
public record AuthenticatedUser(UUID userId, String role) {

    public boolean isPetOwner() {
        return "pet_owner".equals(role);
    }

    public boolean isPetSitter() {
        return "pet_sitter".equals(role);
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
