package com.petcare.carebooking.controller;

import com.petcare.carebooking.dto.RecurringCreateRequest;
import com.petcare.carebooking.dto.RecurringCreateResponse;
import com.petcare.carebooking.dto.SessionSkipRequest;
import com.petcare.carebooking.dto.SessionSkipResponse;
import com.petcare.carebooking.service.RecurringCareBookingService;
import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.AuthenticatedUser;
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
 * 정기 돌봄 API — SVC-04 (RecurringCareBooking / AGG-03).
 *
 * <p>배치 근거: RecurringCareBooking 애그리거트 소유 서비스 = 돌봄 예약 서비스.
 * (1_spack.md 의 '구현 서비스' 표는 뒤섞여 있어 애그리거트 소유 기준으로 재배정 — 충돌 A 계열)
 */
@RestController
@RequestMapping("/api/v1/recurring-carebookings")
public class RecurringCareBookingController {

    private final RecurringCareBookingService recurringService;

    public RecurringCareBookingController(RecurringCareBookingService recurringService) {
        this.recurringService = recurringService;
    }

    /** POST /recurring-carebookings — 정기 돌봄 신청. 역할 [pet_owner], 201. */
    @PostMapping
    public ResponseEntity<ApiResponse<RecurringCreateResponse>> create(
            @Valid @RequestBody RecurringCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetOwner()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
        // 남의 명의로 신청 차단 (입력 신뢰 금지 — validation-bean 규칙 1)
        if (!request.ownerId().equals(requester.userId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        var recurring = recurringService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(RecurringCreateResponse.from(recurring)));
    }

    /**
     * PATCH /recurring-carebookings/{recurringBookingId}/sessions/{sessionId}/skip
     * — 회차 건너뛰기. 역할 [pet_sitter], 200. 요청 본문(skipReason)은 선택.
     */
    @PatchMapping("/{recurringBookingId}/sessions/{sessionId}/skip")
    public ResponseEntity<ApiResponse<SessionSkipResponse>> skipSession(
            @PathVariable UUID recurringBookingId,
            @PathVariable UUID sessionId,
            @Valid @RequestBody(required = false) SessionSkipRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetSitter()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
        String skipReason = request != null ? request.skipReason() : null;

        var session = recurringService.skipSession(
                recurringBookingId, sessionId, skipReason, requester.userId());
        return ResponseEntity.ok(ApiResponse.ok(SessionSkipResponse.from(session)));
    }
}
