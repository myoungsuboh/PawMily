package com.petcare.sitter.controller;

import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.AuthenticatedUser;
import com.petcare.sitter.dto.SitterRegistrationRequest;
import com.petcare.sitter.dto.SitterStatusChangeRequest;
import com.petcare.sitter.dto.SitterStatusResponse;
import com.petcare.sitter.service.SitterRegistrationService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 시터 등록/심사 API — SVC-09 시터 관리 서비스 (Sitter / AGG-10 소유).
 *
 * <p>배치 근거: DEC-02 — Sitter 애그리거트 소유 서비스.
 * (1_spack.md 는 POST /registrations 를 돌봄 예약 서비스로 적으나 생성 셔플 버그 — 충돌 A)
 *
 * <p>두 엔드포인트 모두 🔒 인증 필요 (SitterSecurityConfig: 비-GET 은 authenticated).
 */
@RestController
@RequestMapping("/api/v1/sitters")
public class SitterRegistrationController {

    private final SitterRegistrationService registrationService;

    public SitterRegistrationController(SitterRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    /**
     * POST /api/v1/sitters/registrations — 시터 등록 신청 (story_05_1).
     *
     * <p>스펙: 🔒 인증 필요. 에러 400/401/409/500.
     * <p>역할 게이트는 충돌 N 에 따라 "인증된 사용자 누구나 자기 자신"으로 완화(설명 "로그인한 사용자만").
     * 입력의 userId 는 신뢰하지 않고 토큰과 대조한다 (validation-bean 규칙 1).
     */
    @PostMapping("/registrations")
    public ResponseEntity<ApiResponse<SitterStatusResponse>> register(
            @Valid @RequestBody SitterRegistrationRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        // 남의 userId 로 시터 등록 차단 (입력 신뢰 금지)
        if (!request.userId().equals(requester.userId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }

        SitterStatusResponse res =
                registrationService.register(request.toDomain(), request.availablePetTypes());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(res));
    }

    /**
     * PATCH /api/v1/sitters/{sitterId}/status — 심사 상태 변경 (운영팀, story_05_1).
     *
     * <p>스펙: 🔒 인증 필요, 역할 [admin]. 에러 400 INVALID_STATUS_TRANSITION / 401 / 403 FORBIDDEN_ROLE
     * / 404 SITTER_NOT_FOUND / 500.
     */
    @PatchMapping("/{sitterId}/status")
    public ResponseEntity<ApiResponse<SitterStatusResponse>> changeStatus(
            @PathVariable UUID sitterId,
            @Valid @RequestBody SitterStatusChangeRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        // 운영팀(admin)만 심사할 수 있다 (403 FORBIDDEN_ROLE)
        if (!requester.isAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ROLE);
        }
        // 요청 상태는 승인/거절만 — PENDING 등은 유효한 심사 결과가 아니다 (400)
        if (!request.isDecision()) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION);
        }

        // 심사한 admin 을 감사 컬럼에 남긴다 (soft-delete-audit 규칙 2)
        SitterStatusResponse res =
                registrationService.changeStatus(sitterId, request.status(), requester.userId());
        return ResponseEntity.ok(ApiResponse.ok(res));
    }
}
