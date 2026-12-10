package com.app.toaster.identity.domain;

import com.app.toaster.common.error.BusinessException;
import java.time.Instant;
import java.util.Objects;

public record Device(
        Long id,
        long userId,
        String deviceKey,
        Platform platform,
        String pushToken,
        boolean pushEnabled,
        Instant lastSeenAt
) {

    private static final int MAX_DEVICE_KEY_LENGTH = 64;
    private static final int MAX_PUSH_TOKEN_LENGTH = 512;

    public Device {
        Objects.requireNonNull(platform);
        if (deviceKey == null || deviceKey.isBlank() || deviceKey.length() > MAX_DEVICE_KEY_LENGTH) {
            throw new BusinessException(IdentityErrorCode.INVALID_DEVICE);
        }
    }

    public static Device register(long userId, String deviceKey, Platform platform, String pushToken, Instant now) {
        return new Device(null, userId, deviceKey, platform, pushToken, true, now);
    }

    /**
     * 같은 기기로 다시 로그인했을 때. 푸시 토큰은 앱 재설치 등으로 바뀔 수 있다.
     */
    public Device signedInAgain(Platform platform, String pushToken, Instant now) {
        return new Device(id, userId, deviceKey, platform, pushToken, pushEnabled, now);
    }

    /**
     * 앱이 새 푸시 토큰을 받았거나 알림을 켜고 껐을 때.
     *
     * @param newPushToken null 이면 지금 토큰을 그대로 둔다
     */
    public Device updatePush(String newPushToken, boolean enabled, Instant now) {
        String token = newPushToken == null ? pushToken : newPushToken;
        if (token != null && (token.isBlank() || token.length() > MAX_PUSH_TOKEN_LENGTH)) {
            throw new BusinessException(IdentityErrorCode.INVALID_DEVICE);
        }
        return new Device(id, userId, deviceKey, platform, token, enabled, now);
    }
}
