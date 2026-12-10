package com.app.toaster.legacy.adapter.out.token;

import com.app.toaster.legacy.application.port.out.AccessTokenPort;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

/**
 * API 요청을 인증할 때와 같은 JwtDecoder(서명·만료·발급자)로 검증한다.
 */
@Component
class AccessTokenJwtAdapter implements AccessTokenPort {

    private final JwtDecoder jwtDecoder;

    AccessTokenJwtAdapter(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    public boolean isValid(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            jwtDecoder.decode(token.strip());
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}
