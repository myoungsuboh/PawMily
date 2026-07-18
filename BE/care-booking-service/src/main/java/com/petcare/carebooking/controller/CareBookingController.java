package com.petcare.carebooking.controller;

import com.petcare.carebooking.dto.BookingStatusResponse;
import com.petcare.carebooking.dto.CareBookingCreateRequest;
import com.petcare.carebooking.dto.TimelineResponse;
import com.petcare.carebooking.service.CareBookingService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 돌봄 예약 API — SVC-04 (CareBooking / AGG-02 소유).
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 컨트롤러는 인증·검증·호출·변환만.
 * <p>skills/backEnd/validation-validation-bean.md 규칙 1: 입력의 식별자를 신뢰하지 않고
 * JWT 주체와 대조한다.
 */
@RestController
@RequestMapping("/api/v1/carebookings")
public class CareBookingController {

    private final CareBookingService careBookingService;

    public CareBookingController(CareBookingService careBookingService) {
        this.careBookingService = careBookingService;
    }

    /**
     * POST /api/v1/carebookings — 돌봄 신청 (Story-03.3). 역할 [pet_owner], 201.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BookingStatusResponse>> apply(
            @Valid @RequestBody CareBookingCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        requireRole(requester, Role.PET_OWNER);
        // 남의 명의로 신청 차단 — ownerId 는 반드시 요청 주체여야 한다
        if (!request.ownerId().equals(requester.userId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        var booking = careBookingService.apply(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(BookingStatusResponse.from(booking)));
    }

    /**
     * PATCH /api/v1/carebookings/{bookingId}/accept — 돌봄 수락 (Story-03.3).
     * 역할 [pet_sitter], 소유권 CareBooking.sitterId == requester(시터), 200. 요청 본문 없음.
     */
    @PatchMapping("/{bookingId}/accept")
    public ResponseEntity<ApiResponse<BookingStatusResponse>> accept(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        requireRole(requester, Role.PET_SITTER);
        var booking = careBookingService.accept(bookingId, requester.userId());
        return ResponseEntity.ok(ApiResponse.ok(BookingStatusResponse.from(booking)));
    }

    /**
     * GET /api/v1/carebookings/{bookingId}/timeline — 타임라인 조회 (Story-04.4).
     * 역할 [pet_owner, pet_sitter], 소유권 owner==requester || sitter==requester, 200.
     */
    @GetMapping("/{bookingId}/timeline")
    public ResponseEntity<ApiResponse<TimelineResponse>> timeline(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetOwner() && !requester.isPetSitter()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }

        var events = careBookingService.timeline(bookingId, requester.userId());
        return ResponseEntity.ok(ApiResponse.ok(new TimelineResponse(events)));
    }

    // ── 공통 인증/역할 검사 ──

    private enum Role { PET_OWNER, PET_SITTER }

    private void requireRole(AuthenticatedUser requester, Role role) {
        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        boolean ok = switch (role) {
            case PET_OWNER -> requester.isPetOwner();
            case PET_SITTER -> requester.isPetSitter();
        };
        if (!ok) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
    }
}
