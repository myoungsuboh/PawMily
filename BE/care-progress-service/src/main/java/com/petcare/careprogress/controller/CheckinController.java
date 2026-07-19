package com.petcare.careprogress.controller;

import com.petcare.careprogress.dto.CheckRecordResponse;
import com.petcare.careprogress.service.CheckinService;
import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.AuthenticatedUser;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 체크인/체크아웃 API — SVC-06 돌봄 진행 서비스.
 *
 * <p>둘 다 요청 본문 없음(스펙 미명시 → 본문 없이 확정). 역할 [pet_sitter], 201.
 */
@RestController
@RequestMapping("/api/v1/carebookings")
public class CheckinController {

    private final CheckinService checkinService;

    public CheckinController(CheckinService checkinService) {
        this.checkinService = checkinService;
    }

    /** POST /carebookings/{bookingId}/checkin — 체크인 (Story-04.3). */
    @PostMapping("/{bookingId}/checkin")
    public ResponseEntity<ApiResponse<CheckRecordResponse>> checkin(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal AuthenticatedUser requester) {
        requireSitter(requester);
        var record = checkinService.checkin(bookingId, requester.userId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(CheckRecordResponse.from(record)));
    }

    /** POST /carebookings/{bookingId}/checkout — 체크아웃 (Story-04.3). */
    @PostMapping("/{bookingId}/checkout")
    public ResponseEntity<ApiResponse<CheckRecordResponse>> checkout(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal AuthenticatedUser requester) {
        requireSitter(requester);
        var record = checkinService.checkout(bookingId, requester.userId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(CheckRecordResponse.from(record)));
    }

    private void requireSitter(AuthenticatedUser requester) {
        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetSitter()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
    }
}
