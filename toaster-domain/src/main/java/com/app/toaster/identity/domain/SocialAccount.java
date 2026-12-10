package com.app.toaster.identity.domain;

import java.time.Instant;

public record SocialAccount(Long id, long userId, SocialProvider provider, String subject, Instant createdAt) {

    public static SocialAccount link(long userId, SocialIdentity identity, Instant now) {
        return new SocialAccount(null, userId, identity.provider(), identity.subject(), now);
    }
}
