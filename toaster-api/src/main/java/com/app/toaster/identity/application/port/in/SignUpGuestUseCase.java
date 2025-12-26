package com.app.toaster.identity.application.port.in;

import com.app.toaster.identity.domain.Platform;

/**
 * 로그인 없이 시작하기. 소셜 계정 없는 사용자를 만들고 이 기기의 세션을 연다.
 * 게스트에게 들어올 열쇠는 이 기기의 refresh token 뿐이다: 로그아웃하거나 30일 동안 안 쓰면 다시 들어올 수 없고,
 * 그렇게 된 게스트는 매일 정리 작업이 지운다 ({@link PurgeUnreachableGuestsUseCase}). 남기려면 소셜 계정을 연결한다 ({@link LinkSocialAccountUseCase}).
 */
public interface SignUpGuestUseCase {

    TokenPair signUpGuest(String deviceKey, Platform platform, String pushToken);
}
