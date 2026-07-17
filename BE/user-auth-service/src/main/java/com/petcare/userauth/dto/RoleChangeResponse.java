package com.petcare.userauth.dto;

import com.petcare.userauth.domain.User;
import com.petcare.userauth.domain.UserRole;
import java.util.UUID;

/**
 * PUT /api/v1/users/{userId}/role 응답 본문 (200 OK).
 *
 * <p>1_spack.md: {@code {"userId": "uuid-user", "role": "pet_owner"}}
 */
public record RoleChangeResponse(UUID userId, UserRole role) {

    public static RoleChangeResponse from(User user) {
        return new RoleChangeResponse(user.getId(), user.getRole());
    }
}
