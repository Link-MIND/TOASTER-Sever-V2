package com.app.toaster.identity.domain;

import com.app.toaster.common.crypto.Sha256;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 불투명(opaque) refresh token. 원문은 클라이언트에게만 주고 서버는 {@link #hash()} 만 저장한다.
 */
public record RefreshToken(String value) {

    private static final SecureRandom RANDOM = new SecureRandom();

    public static RefreshToken generate() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return new RefreshToken(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    public String hash() {
        return Sha256.hex(value);
    }
}
