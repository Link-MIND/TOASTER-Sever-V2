package com.app.toaster.identity.domain;

import java.util.Objects;

/**
 * 소셜 서버가 검증해준 신원. nickname 은 제공자가 주지 않으면 null 이다 (Apple).
 */
public record SocialIdentity(SocialProvider provider, String subject, String nickname) {

    public SocialIdentity {
        Objects.requireNonNull(provider);
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("subject is blank");
        }
    }
}
