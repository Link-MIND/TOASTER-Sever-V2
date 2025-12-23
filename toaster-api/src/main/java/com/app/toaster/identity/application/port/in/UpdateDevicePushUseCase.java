package com.app.toaster.identity.application.port.in;

public interface UpdateDevicePushUseCase {

    /**
     * 지금 로그인한 기기의 푸시 설정. 앱은 새 토큰을 받을 때마다, 그리고 설정에서 알림을 켜고 끌 때 부른다.
     *
     * @param pushToken null 이면 지금 토큰을 그대로 둔다
     */
    void update(long userId, long deviceId, String pushToken, boolean enabled);
}
