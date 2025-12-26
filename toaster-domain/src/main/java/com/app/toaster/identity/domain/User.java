package com.app.toaster.identity.domain;

import java.time.Instant;

public record User(Long id, String nickname, String profileImageUrl, Instant createdAt) {

    static final String DEFAULT_NICKNAME = "토스터";
    /** 로그인 없이 시작한 사용자. 소셜 계정을 연결하면 그 닉네임으로 바뀐다 */
    static final String GUEST_NICKNAME = "게스트";
    private static final int MAX_NICKNAME_LENGTH = 50;

    public static User register(String nickname, Instant now) {
        return new User(null, normalizeNickname(nickname), null, now);
    }

    public static User registerGuest(Instant now) {
        return new User(null, GUEST_NICKNAME, null, now);
    }

    /** 빈 닉네임이면 그대로 둔다 */
    public User renamedTo(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return this;
        }
        return new User(id, normalizeNickname(nickname), profileImageUrl, createdAt);
    }

    private static String normalizeNickname(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return DEFAULT_NICKNAME;
        }
        String stripped = nickname.strip();
        return stripped.length() > MAX_NICKNAME_LENGTH ? stripped.substring(0, MAX_NICKNAME_LENGTH) : stripped;
    }
}
