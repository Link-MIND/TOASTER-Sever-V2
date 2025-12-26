package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.SignUpGuestUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.domain.Platform;
import com.app.toaster.identity.domain.User;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SignUpGuestService implements SignUpGuestUseCase {

    private final UserPort userPort;
    private final DeviceSessionOpener sessionOpener;
    private final Clock clock;

    SignUpGuestService(UserPort userPort, DeviceSessionOpener sessionOpener, Clock clock) {
        this.userPort = userPort;
        this.sessionOpener = sessionOpener;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TokenPair signUpGuest(String deviceKey, Platform platform, String pushToken) {
        Instant now = Instant.now(clock);
        User guest = userPort.save(User.registerGuest(now));
        return sessionOpener.open(guest.id(), deviceKey, platform, pushToken, now);
    }
}
