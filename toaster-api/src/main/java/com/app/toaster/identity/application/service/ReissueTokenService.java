package com.app.toaster.identity.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.ReissueTokenUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.application.port.out.IssueTokenPort;
import com.app.toaster.identity.application.port.out.IssueTokenPort.IssuedTokens;
import com.app.toaster.identity.application.port.out.SessionPort;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.RefreshToken;
import com.app.toaster.identity.domain.Session;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * refresh token rotation: 재발급할 때마다 refresh token 도 새로 바뀌고 이전 것은 즉시 무효가 된다.
 */
@Service
class ReissueTokenService implements ReissueTokenUseCase {

    private final SessionPort sessionPort;
    private final IssueTokenPort issueTokenPort;
    private final Clock clock;

    ReissueTokenService(SessionPort sessionPort, IssueTokenPort issueTokenPort, Clock clock) {
        this.sessionPort = sessionPort;
        this.issueTokenPort = issueTokenPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TokenPair reissue(String refreshToken) {
        Instant now = Instant.now(clock);
        Session session = sessionPort.findByRefreshTokenHash(new RefreshToken(refreshToken).hash())
                .orElseThrow(() -> new BusinessException(IdentityErrorCode.INVALID_REFRESH_TOKEN));
        if (session.isExpired(now)) {
            throw new BusinessException(IdentityErrorCode.EXPIRED_REFRESH_TOKEN);
        }

        IssuedTokens tokens = issueTokenPort.issue(session.userId(), session.deviceId(), now);
        sessionPort.save(session.rotate(tokens.refreshToken().hash(), tokens.refreshTokenExpiresAt()));
        return new TokenPair(tokens.accessToken(), tokens.refreshToken().value());
    }
}
