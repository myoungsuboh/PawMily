package com.petcare.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 모든 API 의 공통 응답 래퍼.
 *
 * <p>skills/backEnd/RestController-spring-boot-rest.md 규칙 5:
 * "응답은 공통 포맷 ApiResponse로 감싸 반환한다"
 *
 * <p>프론트엔드는 skills/frontEnd/http-client-api-standard.md 규칙 4에 따라
 * 응답 인터셉터에서 {@code data} 를 한 번만 벗겨낸다. 따라서 화면 코드가 보는 모양은
 * {@code 1_spack.md} 의 응답 본문 정의와 정확히 일치한다.
 *
 * @param success 성공 여부
 * @param data    성공 시 페이로드 (실패 시 null)
 * @param error   실패 시 에러 정보 (성공 시 null)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean success, T data, ApiError error) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> fail(ApiError error) {
        return new ApiResponse<>(false, null, error);
    }
}
