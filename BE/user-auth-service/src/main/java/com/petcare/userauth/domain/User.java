package com.petcare.userauth.domain;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * User 애그리거트 루트 (ENT-18 / AGG-09).
 *
 * <p>도메인 규칙 (2_ddd.md AGG-09):
 * <ul>
 *   <li>{@code email is unique} — DB 부분 유니크 인덱스 ux_users_email 로 강제 (활성 레코드 한정)
 *   <li>{@code role in {pet_owner, pet_sitter, admin}} — {@link UserRole} + DB CHECK 제약
 * </ul>
 *
 * <p>테이블 users. 감사/논리삭제 컬럼은 skills/db/soft-delete-soft-delete-audit.md 규칙 2 를 따른다.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private UUID id;
    private String email;
    private SocialProvider socialProvider;
    private String socialId;
    private UserRole role;

    // 감사 컬럼 (soft-delete-audit 규칙 2)
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime deletedAt;
    private UUID createdBy;
    private UUID updatedBy;
    private UUID deletedBy;

    /** 활성 레코드 여부 (deleted_at IS NULL). */
    public boolean isActive() {
        return deletedAt == null;
    }
}
