package com.app.toaster.legacy.adapter.out.token;

import com.app.toaster.legacy.application.port.out.LegacyTokenPort;
import com.app.toaster.legacy.application.service.LegacyProperties;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.OptionalLong;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * 레거시 JwtService 와 같은 방식으로 검증한다: 서명 키는 jwt.secret 을 <b>Base64 로 인코딩한 문자열</b>의 UTF-8 바이트이고
 * (jjwt 가 키 길이에 맞춰 HS256/384/512 중 하나를 골랐다), 사용자 id 는 문자열 userId 클레임에 있다.
 */
@Component
class LegacyAndroidJwtVerifier implements LegacyTokenPort {

    private static final Set<JWSAlgorithm> ALLOWED = Set.of(JWSAlgorithm.HS256, JWSAlgorithm.HS384, JWSAlgorithm.HS512);

    private final MACVerifier verifier;
    private final Clock clock;

    LegacyAndroidJwtVerifier(LegacyProperties properties, Clock clock) throws JOSEException {
        String secret = properties.androidJwtSecret();
        this.verifier = secret.isEmpty() ? null : new MACVerifier(
                Base64.getEncoder().encodeToString(secret.getBytes(StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8));
        this.clock = clock;
    }

    @Override
    public OptionalLong verifyAndroidToken(String token) {
        if (verifier == null || token == null || token.chars().filter(c -> c == '.').count() != 2) {
            return OptionalLong.empty();
        }
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!ALLOWED.contains(jwt.getHeader().getAlgorithm()) || !jwt.verify(verifier)) {
                return OptionalLong.empty();
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Date expiresAt = claims.getExpirationTime();
            if (expiresAt == null || !expiresAt.toInstant().isAfter(Instant.now(clock))) {
                return OptionalLong.empty();
            }
            Object userId = claims.getClaim("userId");
            return userId == null ? OptionalLong.empty() : OptionalLong.of(Long.parseLong(userId.toString()));
        } catch (ParseException | JOSEException | NumberFormatException e) {
            return OptionalLong.empty();
        }
    }
}
