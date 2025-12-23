package com.app.toaster.identity.domain;

import java.time.Instant;

public record Session(Long id, long userId, long deviceId, String refreshTokenHash, Instant expiresAt) {

    public static Session open(long userId, long deviceId, String refreshTokenHash, Instant expiresAt) {
        return new Session(null, userId, deviceId, refreshTokenHash, expiresAt);
    }

    public Session rotate(String newRefreshTokenHash, Instant newExpiresAt) {
        return new Session(id, userId, deviceId, newRefreshTokenHash, newExpiresAt);
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }
}
