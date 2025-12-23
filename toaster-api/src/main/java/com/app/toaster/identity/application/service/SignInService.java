package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.SignInCommand;
import com.app.toaster.identity.application.port.in.SignInResult;
import com.app.toaster.identity.application.port.in.SignInUseCase;
import com.app.toaster.identity.application.port.out.SocialAccountPort;
import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.application.port.out.VerifySocialIdentityPort;
import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.User;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SignInService implements SignInUseCase {

    private final VerifySocialIdentityPort verifySocialIdentityPort;
    private final UserPort userPort;
    private final SocialAccountPort socialAccountPort;
    private final DeviceSessionOpener sessionOpener;
    private final Clock clock;

    SignInService(VerifySocialIdentityPort verifySocialIdentityPort, UserPort userPort,
                  SocialAccountPort socialAccountPort, DeviceSessionOpener sessionOpener, Clock clock) {
        this.verifySocialIdentityPort = verifySocialIdentityPort;
        this.userPort = userPort;
        this.socialAccountPort = socialAccountPort;
        this.sessionOpener = sessionOpener;
        this.clock = clock;
    }

    @Override
    @Transactional
    public SignInResult signIn(SignInCommand command) {
        Instant now = Instant.now(clock);
        SocialIdentity identity = verifySocialIdentityPort.verify(command.provider(), command.credential());

        var existingAccount = socialAccountPort.findByProviderAndSubject(identity.provider(), identity.subject());
        long userId = existingAccount
                .map(SocialAccount::userId)
                .orElseGet(() -> register(identity, now));

        return new SignInResult(
                userId,
                sessionOpener.open(userId, command.deviceKey(), command.platform(), command.pushToken(), now),
                existingAccount.isEmpty());
    }

    private long register(SocialIdentity identity, Instant now) {
        User user = userPort.save(User.register(identity.nickname(), now));
        socialAccountPort.save(SocialAccount.link(user.id(), identity, now));
        return user.id();
    }
}
