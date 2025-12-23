package com.app.toaster.share.domain;

import java.time.Instant;
import java.util.Comparator;
import java.util.Objects;

public record Member(long collectionId, long userId, MemberRole role, Instant joinedAt) {

    /**
     * 방장 위임 순서: 먼저 참여한 사람부터.
     */
    public static final Comparator<Member> BY_SENIORITY =
            Comparator.comparing(Member::joinedAt).thenComparingLong(Member::userId);

    public Member {
        Objects.requireNonNull(role);
        Objects.requireNonNull(joinedAt);
    }

    public static Member owner(long collectionId, long userId, Instant now) {
        return new Member(collectionId, userId, MemberRole.OWNER, now);
    }

    public static Member join(long collectionId, long userId, MemberRole role, Instant now) {
        return new Member(collectionId, userId, role, now);
    }

    public Member withRole(MemberRole newRole) {
        return new Member(collectionId, userId, newRole, joinedAt);
    }
}
