package com.app.toaster.legacy.application.port.out;

/**
 * v2 가 발급한 access token 이 지금 쓸 수 있는지 본다. 구 앱도 로그인한 뒤에는 legacy 모듈이 발급한 v2 토큰을 들고 있다.
 */
public interface AccessTokenPort {

    /**
     * @return 서명이 맞고 만료되지 않은 v2 access token 이면 true
     */
    boolean isValid(String token);
}
