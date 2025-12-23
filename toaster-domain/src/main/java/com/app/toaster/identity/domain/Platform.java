package com.app.toaster.identity.domain;

public enum Platform {
    IOS,
    ANDROID,
    MACOS,
    /** 브라우저. refresh token 은 httpOnly 쿠키로만 주고받는다. */
    WEB
}
