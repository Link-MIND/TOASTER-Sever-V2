package com.app.toaster.collection.domain;

import com.app.toaster.common.error.ErrorCode;

public enum CollectionErrorCode implements ErrorCode {

    COLLECTION_NOT_FOUND(404, "컬렉션을 찾을 수 없습니다."),
    INVALID_TITLE(400, "컬렉션 이름은 1~30자여야 합니다."),
    DUPLICATED_TITLE(409, "같은 이름의 컬렉션이 이미 있습니다."),
    COLLECTION_LIMIT_EXCEEDED(400, "컬렉션을 더 만들 수 없습니다. 광고를 보면 5개를 더 만들 수 있어요 (최대 200개)."),
    INVALID_ORDER(400, "정렬할 컬렉션 목록이 현재 컬렉션과 일치하지 않습니다.");

    private final int status;
    private final String message;

    CollectionErrorCode(int status, String message) {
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
