package com.app.toaster.link.domain;

import com.app.toaster.common.error.ErrorCode;

public enum LinkErrorCode implements ErrorCode {

    LINK_NOT_FOUND(404, "링크를 찾을 수 없습니다."),
    INVALID_TITLE(400, "제목은 1~200자여야 합니다."),
    TOO_MANY_COLLECTIONS(400, "링크 하나는 컬렉션 20개까지 담을 수 있습니다."),
    COLLECTION_NOT_FOUND(404, "컬렉션을 찾을 수 없습니다.");

    private final int status;
    private final String message;

    LinkErrorCode(int status, String message) {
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
