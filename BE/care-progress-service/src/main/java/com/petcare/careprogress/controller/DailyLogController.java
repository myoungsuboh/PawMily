package com.petcare.careprogress.controller;

import com.petcare.careprogress.dto.DailyLogCreateRequest;
import com.petcare.careprogress.dto.DailyLogResponse;
import com.petcare.careprogress.service.DailyLogService;
import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.AuthenticatedUser;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 돌봄일지 API — SVC-06 돌봄 진행 서비스 (DailyLog / AGG-05 소유).
 *
 * <p>skills/backEnd/RestController-spring-boot-rest.md 규칙 5: 응답은 ApiResponse 로 감싼다.
 */
@RestController
@RequestMapping("/api/v1/carebookings")
public class DailyLogController {

    private final DailyLogService dailyLogService;

    public DailyLogController(DailyLogService dailyLogService) {
        this.dailyLogService = dailyLogService;
    }

    /**
     * POST /carebookings/{bookingId}/dailylogs — 돌봄일지 작성 (Story-04.1).
     * 역할 [pet_sitter], 소유권 CareBooking.sitterId == requester(시터), 201.
     */
    @PostMapping("/{bookingId}/dailylogs")
    public ResponseEntity<ApiResponse<DailyLogResponse>> create(
            @PathVariable UUID bookingId,
            @Valid @RequestBody DailyLogCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetSitter()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        var dailyLog = dailyLogService.create(
                bookingId, request.memo(), request.imageUrl(), requester.userId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(DailyLogResponse.from(dailyLog)));
    }
}
