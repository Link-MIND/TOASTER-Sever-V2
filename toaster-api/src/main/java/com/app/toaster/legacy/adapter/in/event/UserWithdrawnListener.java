package com.app.toaster.legacy.adapter.in.event;

import com.app.toaster.identity.UserWithdrawn;
import com.app.toaster.legacy.application.port.in.ForgetLegacyUserUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 탈퇴 트랜잭션 안에서 동기로 실행된다.
 */
@Component("legacyUserWithdrawnListener")
class UserWithdrawnListener {

    private final ForgetLegacyUserUseCase forgetLegacyUserUseCase;

    UserWithdrawnListener(ForgetLegacyUserUseCase forgetLegacyUserUseCase) {
        this.forgetLegacyUserUseCase = forgetLegacyUserUseCase;
    }

    @EventListener
    void on(UserWithdrawn event) {
        forgetLegacyUserUseCase.forget(event.userId());
    }
}
