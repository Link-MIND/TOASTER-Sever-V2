package com.app.toaster.identity.domain;

import com.app.toaster.common.error.ErrorCode;

public enum IdentityErrorCode implements ErrorCode {

    INVALID_SOCIAL_TOKEN(401, "소셜 로그인 토큰이 유효하지 않습니다."),
    INVALID_REFRESH_TOKEN(401, "유효하지 않은 refresh token 입니다."),
    EXPIRED_REFRESH_TOKEN(401, "refresh token 이 만료되었습니다. 다시 로그인해주세요."),
    INVALID_DEVICE(400, "기기 정보가 올바르지 않습니다."),
    USER_NOT_FOUND(404, "사용자를 찾을 수 없습니다."),
    SOCIAL_ACCOUNT_IN_USE(409, "이미 다른 토스터 계정에 연결된 소셜 계정입니다."),
    PROVIDER_ALREADY_LINKED(409, "이미 같은 종류의 소셜 계정이 연결되어 있습니다."),
    INVALID_NICKNAME(400, "닉네임은 1~10자로, 줄바꿈 없이 입력해주세요."),
    INVALID_AVATAR(400, "고를 수 없는 프로필 이미지입니다.");

    private final int status;
    private final String message;

    IdentityErrorCode(int status, String message) {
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
