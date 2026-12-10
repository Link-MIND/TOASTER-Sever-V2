package com.app.toaster.identity.application.port.out;

import com.app.toaster.identity.domain.SocialProvider;

public interface DisconnectSocialAccountPort {

    /**
     * 제공자 쪽에서 우리 앱과의 연결을 끊는다. 이미 끊긴 계정이면 아무 일도 하지 않는다.
     *
     * @throws RuntimeException 제공자 호출이 실패하면
     */
    void disconnect(SocialProvider provider, String subject);
}
