package com.app.toaster.legacy.application.service;

import com.app.toaster.legacy.application.port.in.ForgetLegacyUserUseCase;
import com.app.toaster.legacy.application.port.out.LegacyAccountPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ForgetLegacyUserService implements ForgetLegacyUserUseCase {

    private final LegacyAccountPort accountPort;

    ForgetLegacyUserService(LegacyAccountPort accountPort) {
        this.accountPort = accountPort;
    }

    @Override
    @Transactional
    public void forget(long userId) {
        accountPort.deleteAllOf(userId);
    }
}
