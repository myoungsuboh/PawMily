package com.petcare.pet.controller;

import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.AuthenticatedUser;
import com.petcare.pet.dto.OwnerDashboardResponse;
import com.petcare.pet.dto.SitterDashboardResponse;
import com.petcare.pet.service.DashboardService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 대시보드 API — SVC-10 펫 관리 서비스.
 *
 * <p>배치 근거: 1_spack.md 와 3_architecture.md 가 이 두 API 에 대해서는 <b>서로 일치</b>하여
 * 펫 관리 서비스로 지정한다. 셔플 흔적이 없으므로 문서를 그대로 따른다
 * (_workspace/spec-conflicts.md 충돌 J — DEC-02 의 예외).
 */
@RestController
@RequestMapping("/api/v1/users")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * GET /api/v1/users/{userId}/dashboard/owner — 보호자 메인 (story_08_1).
     *
     * <p>스펙: 🔒 인증 필요, 역할 [pet_owner], 소유권 {@code User.userId == requester.userId}.
     * 에러: 401 AUTH_REQUIRED / 403 FORBIDDEN_OWNER / 404 USER_NOT_FOUND / 500
     */
    @GetMapping("/{userId}/dashboard/owner")
    public ResponseEntity<ApiResponse<OwnerDashboardResponse>> ownerDashboard(
            @PathVariable UUID userId, @AuthenticationPrincipal AuthenticatedUser requester) {

        requireSelf(userId, requester);
        // 스펙: 필요 역할 [pet_owner]
        if (!requester.isPetOwner() && !requester.isAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.ownerDashboard(userId)));
    }

    /**
     * GET /api/v1/users/{userId}/dashboard/sitter — 시터 메인 (story_08_2).
     *
     * <p>스펙: 🔒 인증 필요, 역할 [pet_sitter], 소유권 {@code User.userId == requester.userId}.
     */
    @GetMapping("/{userId}/dashboard/sitter")
    public ResponseEntity<ApiResponse<SitterDashboardResponse>> sitterDashboard(
            @PathVariable UUID userId, @AuthenticationPrincipal AuthenticatedUser requester) {

        requireSelf(userId, requester);
        // 스펙: 필요 역할 [pet_sitter]
        if (!requester.isPetSitter() && !requester.isAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.sitterDashboard(userId)));
    }

    /** 인증 + 소유권 검사 — "로그인한 본인만 조회 가능합니다" (1_spack.md). */
    private void requireSelf(UUID userId, AuthenticatedUser requester) {
        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.userId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }
    }
}
