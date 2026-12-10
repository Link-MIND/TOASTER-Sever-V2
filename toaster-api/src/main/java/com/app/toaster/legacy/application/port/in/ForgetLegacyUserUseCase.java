package com.app.toaster.legacy.application.port.in;

public interface ForgetLegacyUserUseCase {

    /**
     * 탈퇴한 사용자의 레거시 대응(legacy_user_map)을 지운다.
     */
    void forget(long userId);
}
