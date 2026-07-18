package com.petcare.careschedule.controller;

import com.petcare.careschedule.dto.CareScheduleCreateRequest;
import com.petcare.careschedule.dto.CareScheduleResponse;
import com.petcare.careschedule.service.CareScheduleService;
import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 돌봄 일정 API — SVC-05 돌봄 일정 서비스 (CareSchedule / AGG-04 소유).
 *
 * <p>배치 근거: DEC-02 — CareSchedule 애그리거트 소유 서비스.
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 컨트롤러는 검증·호출·변환만.
 */
@RestController
@RequestMapping("/api/v1/careschedules")
public class CareScheduleController {

    private final CareScheduleService careScheduleService;

    public CareScheduleController(CareScheduleService careScheduleService) {
        this.careScheduleService = careScheduleService;
    }

    /**
     * POST /api/v1/careschedules — 돌봄 일정 등록 (story_02_1).
     *
     * <p>스펙: 🔒 인증 필요, 역할 [pet_owner], 201 Created. 에러 400/401/500.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CareScheduleResponse>> register(
            @Valid @RequestBody CareScheduleCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetOwner() && !requester.isAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }
        // 남의 userId 로 일정 등록 차단 (입력 신뢰 금지 — validation-bean 규칙 1)
        if (!request.userId().equals(requester.userId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }

        var created = careScheduleService.register(request.toDomain(), request.isRecurringWithoutEnd());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(CareScheduleResponse.from(created)));
    }
}
