package com.app.toaster.common.error;

import java.util.Map;

public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Map<String, Object> properties;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, Map.of());
    }

    /**
     * @param properties 응답(ProblemDetail)에 함께 실을 값. 예: 한도 초과 때 남은 개수 {@code remaining}.
     *                   개인정보(URL·토큰 등)는 넣지 않는다
     */
    public BusinessException(ErrorCode errorCode, Map<String, Object> properties) {
        super(errorCode.message());
        this.errorCode = errorCode;
        this.properties = Map.copyOf(properties);
    }

    public ErrorCode errorCode() {
        return errorCode;
    }

    public Map<String, Object> properties() {
        return properties;
    }
}
