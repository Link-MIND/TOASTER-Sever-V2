package com.app.toaster.identity.adapter.out.token;

import com.app.toaster.common.security.JwtProperties;
import com.app.toaster.common.security.TokenClaims;
import com.app.toaster.identity.application.port.out.IssueTokenPort;
import com.app.toaster.identity.domain.RefreshToken;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
class JwtTokenIssuer implements IssueTokenPort {

    private final JwtEncoder encoder;
    private final JwtProperties properties;

    JwtTokenIssuer(JwtEncoder encoder, JwtProperties properties) {
        this.encoder = encoder;
        this.properties = properties;
    }

    @Override
    public IssuedTokens issue(long userId, long deviceId, Instant now) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(TokenClaims.ISSUER)
                .subject(String.valueOf(userId))
                .claim(TokenClaims.DEVICE_ID, deviceId)
                .issuedAt(now)
                .expiresAt(now.plus(properties.accessTokenTtl()))
                .build();
        String accessToken = encoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new IssuedTokens(accessToken, RefreshToken.generate(), now.plus(properties.refreshTokenTtl()));
    }
}
