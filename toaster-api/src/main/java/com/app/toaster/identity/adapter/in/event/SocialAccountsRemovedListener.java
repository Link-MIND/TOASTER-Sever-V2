package com.app.toaster.identity.adapter.in.event;

import com.app.toaster.identity.application.port.in.DisconnectSocialAccountsUseCase;
import com.app.toaster.identity.domain.SocialAccountsRemoved;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * 탈퇴가 커밋된 뒤 비동기로 소셜 제공자 쪽 연결을 끊는다. 외부 호출이 느리거나 실패해도 탈퇴 응답에는 영향이 없다.
 */
@Component
class SocialAccountsRemovedListener {

    private final DisconnectSocialAccountsUseCase disconnectSocialAccountsUseCase;

    SocialAccountsRemovedListener(DisconnectSocialAccountsUseCase disconnectSocialAccountsUseCase) {
        this.disconnectSocialAccountsUseCase = disconnectSocialAccountsUseCase;
    }

    @ApplicationModuleListener
    void on(SocialAccountsRemoved event) {
        disconnectSocialAccountsUseCase.disconnect(event.accounts());
    }
}
