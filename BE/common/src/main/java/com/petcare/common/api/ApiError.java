package com.petcare.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * 에러 응답 본문.
 *
 * <p>{@code code} 와 {@code message} 는 1_spack.md 의 "에러 응답 (Error cases)" 표를 그대로 따른다.
 *
 * @param code    스펙에 정의된 에러 코드 (예: INVALID_TOKEN)
 * @param message 사용자에게 보여줄 메시지 (예: 유효하지 않은 인증 토큰입니다)
 * @param fields  검증 실패한 필드별 상세. 스펙 요구사항:
 *                "필수 정보가 누락되거나 유효하지 않은 형식으로 입력되면, 시스템은 해당 필드에 대한
 *                구체적인 오류 메시지를 표시하고, 저장 요청을 거부해야 한다" (POL-06, POL-09)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(String code, String message, List<FieldError> fields) {

    public static ApiError of(String code, String message) {
        return new ApiError(code, message, null);
    }

    public static ApiError of(String code, String message, List<FieldError> fields) {
        return new ApiError(code, message, fields == null || fields.isEmpty() ? null : fields);
    }

    /** 필드 단위 검증 오류. */
    public record FieldError(String field, String message) {}
}
