package com.petcare.userauth.security;

import com.petcare.userauth.domain.UserRole;
import java.util.UUID;

/**
 * 검증된 액세스 토큰에서 뽑아낸 요청 주체.
 *
 * <p>{@code @AuthenticationPrincipal} 로 컨트롤러에 주입되어 소유권 검사에 쓰인다
 * (예: {@code User.userId == requester.userId}).
 */
public record AuthenticatedUser(UUID userId, UserRole role) {}
