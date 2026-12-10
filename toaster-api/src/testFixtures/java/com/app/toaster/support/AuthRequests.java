package com.app.toaster.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.app.toaster.common.security.TokenClaims;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

public final class AuthRequests {

    public static final long USER_ID = 1L;
    public static final long DEVICE_ID = 10L;

    private AuthRequests() {
    }

    /**
     * 로그인한 사용자(USER_ID, DEVICE_ID)로 요청한다.
     */
    public static RequestPostProcessor signedIn() {
        return jwt().jwt(token -> token.subject(String.valueOf(USER_ID)).claim(TokenClaims.DEVICE_ID, DEVICE_ID));
    }
}
