package com.app.toaster.identity.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.SignInVerifiedUserUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.Platform;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SignInVerifiedUserService implements SignInVerifiedUserUseCase {

    private final UserPort userPort;
    private final DeviceSessionOpener sessionOpener;
    private final Clock clock;

    SignInVerifiedUserService(UserPort userPort, DeviceSessionOpener sessionOpener, Clock clock) {
        this.userPort = userPort;
        this.sessionOpener = sessionOpener;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TokenPair signIn(long userId, String deviceKey, Platform platform) {
        if (userPort.findById(userId).isEmpty()) {
            throw new BusinessException(IdentityErrorCode.USER_NOT_FOUND);
        }
        return sessionOpener.open(userId, deviceKey, platform, null, Instant.now(clock));
    }
}
