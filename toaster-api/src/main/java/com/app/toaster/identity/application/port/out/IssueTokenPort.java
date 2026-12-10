package com.app.toaster.identity.application.port.out;

import com.app.toaster.identity.domain.RefreshToken;
import java.time.Instant;

public interface IssueTokenPort {

    IssuedTokens issue(long userId, long deviceId, Instant now);

    record IssuedTokens(String accessToken, RefreshToken refreshToken, Instant refreshTokenExpiresAt) {
    }
}
