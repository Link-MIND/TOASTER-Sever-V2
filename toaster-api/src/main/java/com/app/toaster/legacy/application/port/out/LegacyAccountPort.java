package com.app.toaster.legacy.application.port.out;

import java.util.Optional;

/**
 * legacy_user_map: 레거시 DB(IOS / ANDROID)의 사용자 id → v2 사용자 id.
 */
public interface LegacyAccountPort {

    Optional<Long> findUserId(String source, long legacyUserId);

    /**
     * 이관 때 남긴 레거시 refresh token 해시가 tokenHash 와 같으면 지우고 true. 같은 토큰은 한 번만 성공한다.
     */
    boolean consumeRefreshToken(String source, long legacyUserId, String tokenHash);

    void deleteAllOf(long userId);
}
