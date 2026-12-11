package com.app.toaster.share.domain;

import com.app.toaster.common.error.ErrorCode;

public enum ShareErrorCode implements ErrorCode {

    SHARED_COLLECTION_NOT_FOUND(404, "공용 컬렉션을 찾을 수 없습니다."),
    ITEM_NOT_FOUND(404, "공용 컬렉션의 링크를 찾을 수 없습니다."),
    MEMBER_NOT_FOUND(404, "멤버를 찾을 수 없습니다."),
    INVITE_NOT_FOUND(404, "초대 링크가 만료되었거나 존재하지 않습니다."),
    INVALID_TITLE(400, "공용 컬렉션 이름은 1~30자여야 합니다."),
    INVALID_ITEM_TITLE(400, "제목은 1~200자여야 합니다."),
    INVALID_INVITE_ROLE(400, "초대 권한은 EDITOR 또는 VIEWER 만 가능합니다."),
    CANNOT_REMOVE_OWNER(400, "방장은 내보낼 수 없습니다."),
    MEMBER_LIMIT_EXCEEDED(409, "공용 컬렉션 멤버는 100명까지입니다."),
    ITEM_LIMIT_EXCEEDED(400, "공용 컬렉션에는 링크를 5000개까지 담을 수 있습니다."),
    SOCIAL_ACCOUNT_REQUIRED(403, "로그인 없이 시작한 계정은 카카오나 Apple 계정을 연결한 뒤에 할 수 있어요."),
    CANNOT_REPORT_OWN_ITEM(400, "내가 올린 링크는 신고할 수 없어요. 지우기를 눌러 주세요."),
    IMPORT_LIMIT_EXCEEDED(429, "공용 컬렉션에는 한 시간에 링크를 30개까지 넣을 수 있어요. 개수를 줄이거나 잠시 뒤 다시 해 주세요.");

    private final int status;
    private final String message;

    ShareErrorCode(int status, String message) {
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
