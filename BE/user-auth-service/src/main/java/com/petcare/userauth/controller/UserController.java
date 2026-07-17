package com.petcare.userauth.controller;

import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.domain.User;
import com.petcare.userauth.dto.RoleChangeRequest;
import com.petcare.userauth.dto.RoleChangeResponse;
import com.petcare.userauth.security.AuthenticatedUser;
import com.petcare.userauth.service.UserAccountService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 사용자 API — SVC-08 사용자 인증 서비스.
 *
 * <p>배치 근거: _workspace/decisions.md DEC-02 — User 애그리거트(AGG-09) 소유 서비스.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserAccountService userAccountService;

    public UserController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    /**
     * PUT /api/v1/users/{userId}/role — 사용자 역할 선택 (story_06_2).
     *
     * <p>스펙의 인증/권한 정의:
     * <ul>
     *   <li>🔒 인증 필요 → 401 AUTH_REQUIRED
     *   <li>소유권 검사 {@code User.userId == requester.userId} → 403 FORBIDDEN_OWNER
     *   <li>유효하지 않은 역할 → 400 INVALID_ROLE
     *   <li>사용자 없음 → 404 USER_NOT_FOUND
     * </ul>
     */
    @PutMapping("/{userId}/role")
    public ResponseEntity<ApiResponse<RoleChangeResponse>> changeRole(
            @PathVariable UUID userId,
            @Valid @RequestBody RoleChangeRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        // 인증 필요 (스펙: 401 AUTH_REQUIRED)
        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }

        // 소유권 검사 — 스펙: User.userId == requester.userId (403 FORBIDDEN_OWNER)
        // "로그인한 사용자 본인만 역할을 변경할 수 있습니다"
        if (!requester.userId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }

        // admin 자가 승격 차단 — 스펙상 요청 허용 값은 pet_owner|pet_sitter 뿐
        if (!request.isSelectable()) {
            throw new BusinessException(ErrorCode.INVALID_ROLE);
        }

        User updated = userAccountService.changeRole(userId, request.role());
        return ResponseEntity.ok(ApiResponse.ok(RoleChangeResponse.from(updated)));
    }
}
