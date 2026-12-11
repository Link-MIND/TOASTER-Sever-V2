package com.app.toaster.identity.domain;

import java.util.Locale;
import java.util.Optional;

/**
 * 프로필 이미지로 고를 수 있는 기본 아바타. 사진 업로드는 받지 않는다 (저장소·유해 이미지 검수가 필요 없게).
 * 이미지는 웹 {@code public/avatars/{key}.png} 에 있고, 주소는 {@code toaster.identity.profile.avatar-base-url} 로 만든다.
 * 순서가 선택 화면의 순서다. 키는 DB 에 저장되므로 이름을 바꾸지 않는다 (없애려면 V 마이그레이션으로 값을 먼저 옮긴다).
 */
public enum Avatar {
    CRUST,
    CHAR,
    BUTTER,
    JAM,
    MINT,
    SKY;

    /** API·DB 에 쓰는 값. 예: "crust" */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<Avatar> fromKey(String key) {
        if (key == null) {
            return Optional.empty();
        }
        for (Avatar avatar : values()) {
            if (avatar.key().equals(key)) {
                return Optional.of(avatar);
            }
        }
        return Optional.empty();
    }
}
