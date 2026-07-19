package com.petcare.carebooking.controller;

import com.petcare.carebooking.dto.PreMeetingCreateRequest;
import com.petcare.carebooking.dto.PreMeetingResponse;
import com.petcare.carebooking.dto.PreMeetingStatusResponse;
import com.petcare.carebooking.dto.PreMeetingStatusUpdateRequest;
import com.petcare.carebooking.service.PreMeetingService;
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
 * 사전 미팅 API — SVC-04 (PreMeeting, CareBooking 애그리거트 소속).
 *
 * <p>배치 근거: PreMeeting 은 2_ddd DENT-03 상 CareBooking 애그리거트 소속 → 돌봄 예약 서비스.
 * (1_spack.md 의 '구현 서비스' 표는 뒤섞여 있어 애그리거트 소유 기준으로 재배정 — 충돌 A 계열)
 */
@RestController
@RequestMapping("/api/v1")
public class PreMeetingController {

    private final PreMeetingService preMeetingService;

    public PreMeetingController(PreMeetingService preMeetingService) {
        this.preMeetingService = preMeetingService;
    }

    /** POST /carebookings/{bookingId}/premeetings — 사전 미팅 예약. 역할 [pet_owner], 201. */
    @PostMapping("/carebookings/{bookingId}/premeetings")
    public ResponseEntity<ApiResponse<PreMeetingResponse>> create(
            @PathVariable UUID bookingId,
            @Valid @RequestBody PreMeetingCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        requirePetOwner(requester);
        var meeting = preMeetingService.create(bookingId, request.scheduledTime(), requester.userId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(PreMeetingResponse.from(meeting)));
    }

    /** PATCH /premeetings/{meetingId}/status — 미팅 수락/거절. 역할 [pet_sitter], 200. */
    @PatchMapping("/premeetings/{meetingId}/status")
    public ResponseEntity<ApiResponse<PreMeetingStatusResponse>> updateStatus(
            @PathVariable UUID meetingId,
            @Valid @RequestBody PreMeetingStatusUpdateRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetSitter()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
        // 요청 목표 상태는 ACCEPTED|CANCELLED 만 허용 (그 외는 유효하지 않은 전이)
        if (!request.isAllowedTarget()) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION);
        }

        var meeting = preMeetingService.updateStatus(meetingId, request.status(), requester.userId());
        return ResponseEntity.ok(ApiResponse.ok(PreMeetingStatusResponse.from(meeting)));
    }

    private void requirePetOwner(AuthenticatedUser requester) {
        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetOwner()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
    }
}
