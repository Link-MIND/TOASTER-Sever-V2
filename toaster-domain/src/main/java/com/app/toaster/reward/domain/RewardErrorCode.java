package com.app.toaster.reward.domain;

import com.app.toaster.common.error.ErrorCode;

public enum RewardErrorCode implements ErrorCode {
    REWARD_NOT_FOUND(404, "보상을 찾을 수 없습니다."),
    INVALID_REWARD_TARGET(400, "보상 대상이 올바르지 않습니다."),
    REWARD_NOT_APPLICABLE(409, "지금은 이 보상을 받을 수 없어요."),
    REWARD_NOT_VERIFIED(409, "광고 시청을 확인하고 있어요. 잠시 후 다시 눌러주세요."),
    REWARD_EXPIRED(410, "보상을 받을 수 있는 시간이 지났어요."),
    REWARD_DAILY_LIMIT(429, "오늘은 광고 보상을 모두 받았어요. 내일 다시 받을 수 있어요.");

    private final int status;
    private final String message;

    RewardErrorCode(int status, String message) {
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
