package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.application.port.out.DevicePort;
import com.app.toaster.identity.application.port.out.IssueTokenPort;
import com.app.toaster.identity.application.port.out.IssueTokenPort.IssuedTokens;
import com.app.toaster.identity.application.port.out.SessionPort;
import com.app.toaster.identity.domain.Device;
import com.app.toaster.identity.domain.Platform;
import com.app.toaster.identity.domain.Session;
import java.time.Instant;
import org.springframework.stereotype.Component;

/**
 * 본인 확인이 끝난 사용자에게 기기를 등록(또는 갱신)하고 그 기기의 세션을 연다. 기기당 세션은 하나라 다시 열면 회전된다.
 */
@Component
class DeviceSessionOpener {

    private final DevicePort devicePort;
    private final SessionPort sessionPort;
    private final IssueTokenPort issueTokenPort;

    DeviceSessionOpener(DevicePort devicePort, SessionPort sessionPort, IssueTokenPort issueTokenPort) {
        this.devicePort = devicePort;
        this.sessionPort = sessionPort;
        this.issueTokenPort = issueTokenPort;
    }

    TokenPair open(long userId, String deviceKey, Platform platform, String pushToken, Instant now) {
        Device device = devicePort.save(devicePort.findByUserIdAndDeviceKey(userId, deviceKey)
                .map(found -> found.signedInAgain(platform, pushToken, now))
                .orElseGet(() -> Device.register(userId, deviceKey, platform, pushToken, now)));
        IssuedTokens tokens = issueTokenPort.issue(userId, device.id(), now);
        String refreshTokenHash = tokens.refreshToken().hash();
        sessionPort.save(sessionPort.findByDeviceId(device.id())
                .map(session -> session.rotate(refreshTokenHash, tokens.refreshTokenExpiresAt()))
                .orElseGet(() -> Session.open(userId, device.id(), refreshTokenHash, tokens.refreshTokenExpiresAt())));
        return new TokenPair(tokens.accessToken(), tokens.refreshToken().value());
    }
}
