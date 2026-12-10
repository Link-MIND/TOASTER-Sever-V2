package com.app.toaster.legacy.application.port.out;

import java.util.OptionalLong;

/**
 * 구 Android 서버(infra-test)가 발급한 JWT 를 그 서버의 비밀키로 검증한다.
 */
public interface LegacyTokenPort {

    /**
     * @return 서명이 맞고 만료되지 않았으면 레거시 사용자 id. 레거시 토큰이 아니거나(v2 토큰 등) 검증에 실패하면 empty
     */
    OptionalLong verifyAndroidToken(String token);
}
