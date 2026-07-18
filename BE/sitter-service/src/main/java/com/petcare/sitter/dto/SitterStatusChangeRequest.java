package com.petcare.sitter.dto;

import com.petcare.sitter.domain.SitterStatus;
import jakarta.validation.constraints.NotNull;

/**
 * PATCH /api/v1/sitters/{sitterId}/status 요청 본문.
 *
 * <p>1_spack.md: {@code | status | enum | O | enum: APPROVED|REJECTED |}
 * <p>PENDING 은 <b>변경 대상이 될 수 없다</b> (심사 결과는 승인/거절뿐). 검증은 {@link #isDecision()}.
 */
public record SitterStatusChangeRequest(
        @NotNull(message = "status 는 필수입니다")
        SitterStatus status) {

    /** 요청된 상태가 심사 결과(APPROVED|REJECTED)인가. PENDING 은 허용하지 않는다. */
    public boolean isDecision() {
        return status == SitterStatus.APPROVED || status == SitterStatus.REJECTED;
    }
}
