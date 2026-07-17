package com.petcare.common.error;

/**
 * 비즈니스 규칙 위반. {@link GlobalExceptionHandler} 가 스펙에 정의된 상태/코드/메시지로 변환한다.
 *
 * <p>서비스 레이어에서 던지고, 컨트롤러는 잡지 않는다
 * (skills/frontEnd/http-client-api-standard.md 규칙 6의 백엔드판 —
 * 잡아서 그대로 다시 던지기만 하는 무의미한 try-catch 금지).
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final transient ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.message());
        this.errorCode = errorCode;
    }

    /** 원인 예외를 보존해야 할 때 사용 (예: 소셜 서비스 호출 실패). */
    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.message(), cause);
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
