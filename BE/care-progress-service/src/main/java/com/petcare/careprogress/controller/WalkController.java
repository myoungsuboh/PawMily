package com.petcare.careprogress.controller;

import com.petcare.careprogress.dto.WalkEndRequest;
import com.petcare.careprogress.dto.WalkEndResponse;
import com.petcare.careprogress.dto.WalkResponse;
import com.petcare.careprogress.dto.WalkStartResponse;
import com.petcare.careprogress.service.WalkService;
import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.AuthenticatedUser;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 산책 경로 API — SVC-06 돌봄 진행 서비스 (WalkRecord / AGG-06).
 *
 * <p>start/end 는 [pet_sitter], 조회는 [pet_owner, pet_sitter]. 소유권은 서비스가 재검증.
 */
@RestController
@RequestMapping("/api/v1/carebookings")
public class WalkController {

    private final WalkService walkService;

    public WalkController(WalkService walkService) {
        this.walkService = walkService;
    }

    /** POST /carebookings/{bookingId}/walks/start — 산책 시작 (본문 없음). 201. */
    @PostMapping("/{bookingId}/walks/start")
    public ResponseEntity<ApiResponse<WalkStartResponse>> start(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal AuthenticatedUser requester) {
        requireSitter(requester);
        var walk = walkService.start(bookingId, requester.userId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(WalkStartResponse.from(walk)));
    }

    /** POST /carebookings/{bookingId}/walks/end — 산책 종료(좌표 저장). 200. */
    @PostMapping("/{bookingId}/walks/end")
    public ResponseEntity<ApiResponse<WalkEndResponse>> end(
            @PathVariable UUID bookingId,
            @Valid @RequestBody WalkEndRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {
        requireSitter(requester);
        var walk = walkService.end(bookingId, request.pathPoints(), requester.userId());
        return ResponseEntity.ok(ApiResponse.ok(WalkEndResponse.from(walk)));
    }

    /** GET /carebookings/{bookingId}/walks — 산책 경로 조회. 200. 보호자·시터. */
    @GetMapping("/{bookingId}/walks")
    public ResponseEntity<ApiResponse<WalkResponse>> getWalks(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal AuthenticatedUser requester) {
        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetOwner() && !requester.isPetSitter()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ACCESS);
        }
        var walk = walkService.getWalks(bookingId, requester.userId());
        return ResponseEntity.ok(ApiResponse.ok(walk));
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
