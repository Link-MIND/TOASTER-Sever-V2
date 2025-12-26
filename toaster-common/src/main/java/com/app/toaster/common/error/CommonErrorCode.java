package com.app.toaster.common.error;

public enum CommonErrorCode implements ErrorCode {

    INVALID_INPUT(400, "요청 값이 올바르지 않습니다."),
    INVALID_CURSOR(400, "커서 값이 올바르지 않습니다."),
    INVALID_URL(400, "http(s) 링크만 저장할 수 있습니다."),
    FORBIDDEN(403, "권한이 없습니다."),
    UNAUTHORIZED(401, "인증이 필요합니다."),
    NOT_FOUND(404, "요청한 경로를 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED(405, "지원하지 않는 요청 방식입니다."),
    CONFLICT(409, "동시에 같은 요청이 처리되었습니다. 다시 시도해주세요."),
    TOO_MANY_REQUESTS(429, "요청이 너무 많습니다. 잠시 후 다시 시도해주세요."),
    INTERNAL_ERROR(500, "서버 오류가 발생했습니다.");

    private final int status;
    private final String message;

    CommonErrorCode(int status, String message) {
        this.status = status;
        this.message = message;
    }

    @Override
    public int status() {
        return status;
    }

    @Override
    public String message() {
        return message;
    }
}
