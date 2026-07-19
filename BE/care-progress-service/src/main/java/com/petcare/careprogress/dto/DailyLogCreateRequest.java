package com.petcare.careprogress.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

/**
 * POST /api/v1/carebookings/{bookingId}/dailylogs 요청 본문.
 *
 * <p>1_spack.md: {@code memo}(필수, len&lt;=500), {@code imageUrl}(선택, url 형식).
 * <p>sitterId·petId 는 요청에 없다 — 서버가 예약에서 파생한다(입력 신뢰 금지, validation-bean 규칙 1).
 */
public record DailyLogCreateRequest(
        @NotBlank(message = "돌봄일지 메모는 필수입니다")
        @Size(max = 500, message = "메모는 500자 이하여야 합니다")
        String memo,

        // 스펙상 url 형식 — 선택 필드라 null/미입력은 통과하고, 값이 있으면 URL 형식을 강제한다.
        // (validation-bean 규칙 4: 형식 제약은 입력 모델에 선언적으로)
        @URL(message = "올바른 이미지 URL 이 아닙니다")
        @Size(max = 2048, message = "이미지 URL 이 너무 깁니다")
        String imageUrl) {
}
