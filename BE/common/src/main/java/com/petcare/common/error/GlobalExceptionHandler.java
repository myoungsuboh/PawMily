package com.petcare.common.error;

import com.petcare.common.api.ApiError;
import com.petcare.common.api.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 전역 예외 처리 — 모든 서비스가 동일한 에러 응답을 내도록 한 곳에서 변환한다.
 *
 * <p>skills/backEnd/RestController-spring-boot-rest.md — "전역 예외 처리"
 * <p>skills/backEnd/validation-validation-bean.md — 검증 실패를 필드별 메시지로 변환
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 비즈니스 규칙 위반 — 스펙에 정의된 코드/메시지/상태로 변환. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
        ErrorCode code = e.errorCode();
        // 4xx 는 호출자가 고칠 수 있는 오류 → warn. 5xx 만 스택과 함께 error.
        if (code.status().is5xxServerError()) {
            log.error("business error: {}", code, e);
        } else {
            log.warn("business error: {} - {}", code, e.getMessage());
        }
        // e.getMessage() 는 기본 생성자에서 code.message() 로 설정되므로 기본 경우 동일하고,
        // 메시지 오버라이드 생성자를 쓴 경우에만 다른 메시지가 노출된다 (code 는 그대로 유지).
        return ResponseEntity.status(code.status())
                .body(ApiResponse.fail(ApiError.of(code.name(), e.getMessage())));
    }

    /**
     * @Valid 본문 검증 실패 → 400 INVALID_INPUT + 필드별 메시지.
     *
     * <p>스펙 요구: "해당 필드에 대한 구체적인 오류 메시지를 표시하고, 저장 요청을 거부해야 한다"
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        List<ApiError.FieldError> fields = e.getBindingResult().getFieldErrors().stream()
                .map(f -> new ApiError.FieldError(f.getField(), f.getDefaultMessage()))
                .toList();
        log.warn("validation failed: {}", fields);
        return ResponseEntity.status(ErrorCode.INVALID_INPUT.status())
                .body(ApiResponse.fail(ApiError.of(
                        ErrorCode.INVALID_INPUT.name(), ErrorCode.INVALID_INPUT.message(), fields)));
    }

    /** @Validated 파라미터 검증 실패. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraint(ConstraintViolationException e) {
        List<ApiError.FieldError> fields = e.getConstraintViolations().stream()
                .map(v -> new ApiError.FieldError(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        log.warn("constraint violation: {}", fields);
        return ResponseEntity.status(ErrorCode.INVALID_INPUT.status())
                .body(ApiResponse.fail(ApiError.of(
                        ErrorCode.INVALID_INPUT.name(), ErrorCode.INVALID_INPUT.message(), fields)));
    }

    /** 잘못된 JSON, 잘못된 enum 값 등 → 400. */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiResponse<Void>> handleMalformed(Exception e) {
        log.warn("malformed request: {}", e.getMessage());
        return ResponseEntity.status(ErrorCode.INVALID_INPUT.status())
                .body(ApiResponse.fail(ApiError.of(
                        ErrorCode.INVALID_INPUT.name(), ErrorCode.INVALID_INPUT.message())));
    }

    /**
     * 처리되지 않은 예외 → 500.
     *
     * <p>내부 예외 메시지를 응답에 넣지 않는다 — 스택/내부 구조가 새어나가면 공격 표면이 된다
     * (skills/security/sanitize-owasp-top10.md).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception e) {
        log.error("unhandled exception", e);
        return ResponseEntity.status(ErrorCode.INTERNAL_SERVER_ERROR.status())
                .body(ApiResponse.fail(ApiError.of(
                        ErrorCode.INTERNAL_SERVER_ERROR.name(), ErrorCode.INTERNAL_SERVER_ERROR.message())));
    }
}
