package com.petcare.userauth.dto;

import com.petcare.userauth.domain.UserRole;
import jakarta.validation.constraints.NotNull;

/**
 * PUT /api/v1/users/{userId}/role 요청 본문.
 *
 * <p>1_spack.md: {@code | role | enum | O | enum: pet_owner|pet_sitter | 선택할 사용자 역할 |}
 *
 * <p>주의: 요청에 허용되는 값은 {@code pet_owner|pet_sitter} 뿐이다 — {@code admin} 은 제외.
 * 사용자가 스스로 관리자 권한을 부여하는 권한 상승을 막는다
 * (skills/security/sanitize-owasp-top10.md — Broken Access Control).
 * 이 검사는 {@link #isSelectable()} 로 강제한다.
 */
public record RoleChangeRequest(
        @NotNull(message = "role 은 필수입니다")
        UserRole role) {

    /** 회원가입 시 사용자가 직접 선택 가능한 역할인가 (admin 승격 차단). */
    public boolean isSelectable() {
        return role == UserRole.PET_OWNER || role == UserRole.PET_SITTER;
    }
}
