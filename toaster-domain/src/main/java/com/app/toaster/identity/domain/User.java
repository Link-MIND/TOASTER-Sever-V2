package com.app.toaster.identity.domain;

import com.app.toaster.common.error.BusinessException;

import java.time.Instant;

/**
 * @param avatar 고른 기본 아바타. 고르지 않았으면 null (앱이 기본 이미지를 보인다)
 */
public record User(Long id, String nickname, Avatar avatar, Instant createdAt) {

    static final String DEFAULT_NICKNAME = "토스터";
    /** 로그인 없이 시작한 사용자. 소셜 계정을 연결하면 그 닉네임으로 바뀐다 (직접 바꾼 적이 없을 때만) */
    static final String GUEST_NICKNAME = "게스트";
    /** 소셜 닉네임을 받을 때의 상한 (DB 컬럼 50자). 사용자가 직접 바꿀 때는 {@link #MAX_CHOSEN_NICKNAME_LENGTH} */
    private static final int MAX_NICKNAME_LENGTH = 50;
    /** 사용자가 직접 정하는 닉네임 길이 (글자 수, 이모지도 한 글자). 공용 컬렉션 카드에 잘리지 않게 짧게 */
    public static final int MAX_CHOSEN_NICKNAME_LENGTH = 10;

    public static User register(String nickname, Instant now) {
        return new User(null, normalizeNickname(nickname), null, now);
    }

    public static User registerGuest(Instant now) {
        return new User(null, GUEST_NICKNAME, null, now);
    }

    /** 소셜 계정의 닉네임으로. 빈 닉네임이면 그대로 둔다 */
    public User renamedTo(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return this;
        }
        return new User(id, normalizeNickname(nickname), avatar, createdAt);
    }

    /**
     * 사용자가 마이페이지에서 정한 닉네임. 앞뒤 공백을 지우고 1~10자, 줄바꿈·제어 문자는 받지 않는다.
     * 다른 사람과 같은 닉네임은 허용한다.
     */
    public User withChosenNickname(String nickname) {
        String stripped = nickname == null ? "" : nickname.strip();
        int length = stripped.codePointCount(0, stripped.length());
        if (length < 1 || length > MAX_CHOSEN_NICKNAME_LENGTH
                || stripped.codePoints().anyMatch(c -> Character.isISOControl(c) || Character.getType(c) == Character.LINE_SEPARATOR
                || Character.getType(c) == Character.PARAGRAPH_SEPARATOR)) {
            throw new BusinessException(IdentityErrorCode.INVALID_NICKNAME);
        }
        return new User(id, stripped, avatar, createdAt);
    }

    /** null 이면 고른 아바타를 지운다 (기본 이미지로) */
    public User withAvatar(Avatar avatar) {
        return new User(id, nickname, avatar, createdAt);
    }

    /** 게스트로 시작해 아직 닉네임을 바꾸지 않았는지. 소셜 계정을 연결할 때 소셜 닉네임으로 바꿔도 되는지 판단한다 */
    public boolean hasGuestNickname() {
        return GUEST_NICKNAME.equals(nickname);
    }

    private static String normalizeNickname(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return DEFAULT_NICKNAME;
        }
        String stripped = nickname.strip();
        return stripped.length() > MAX_NICKNAME_LENGTH ? stripped.substring(0, MAX_NICKNAME_LENGTH) : stripped;
    }
}
