package com.app.toaster.identity.application.port.in;

import com.app.toaster.identity.domain.Platform;

/**
 * 소셜 로그인 없이, 다른 방법으로 이미 본인임이 확인된 사용자에게 세션을 연다.
 * 지금은 legacy 모듈만 쓴다: 업데이트할 수 없는 구 Android 앱이 들고 있던 레거시 refresh token 을 검증한 뒤 v2 토큰으로 바꿀 때.
 * 소셜 검증을 건너뛰므로 호출하는 쪽이 본인 확인을 책임진다.
 */
public interface SignInVerifiedUserUseCase {

    /**
     * @throws com.app.toaster.common.error.BusinessException 사용자가 없으면 (예: 이미 탈퇴)
     */
    TokenPair signIn(long userId, String deviceKey, Platform platform);
}
