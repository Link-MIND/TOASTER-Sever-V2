package com.app.toaster.identity.domain;

import java.time.Instant;

public record User(Long id, String nickname, String profileImageUrl, Instant createdAt) {

    static final String DEFAULT_NICKNAME = "토스터";
    private static final int MAX_NICKNAME_LENGTH = 50;

    public static User register(String nickname, Instant now) {
        return new User(null, normalizeNickname(nickname), null, now);
    }

    private static String normalizeNickname(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return DEFAULT_NICKNAME;
        }
        String stripped = nickname.strip();
        return stripped.length() > MAX_NICKNAME_LENGTH ? stripped.substring(0, MAX_NICKNAME_LENGTH) : stripped;
    }
}
