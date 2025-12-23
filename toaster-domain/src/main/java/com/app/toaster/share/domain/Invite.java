package com.app.toaster.share.domain;

import com.app.toaster.common.error.BusinessException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Objects;

/**
 * 공용 컬렉션 초대 링크. 토큰을 아는 사람은 누구나 role 권한으로 참여할 수 있다 (카톡/X 공유용).
 */
public record Invite(Long id, long collectionId, String token, MemberRole role, long createdBy, Instant createdAt,
                     Instant revokedAt) {

    private static final SecureRandom RANDOM = new SecureRandom();

    public Invite {
        Objects.requireNonNull(token);
        Objects.requireNonNull(role);
        if (role == MemberRole.OWNER) {
            throw new BusinessException(ShareErrorCode.INVALID_INVITE_ROLE);
        }
    }

    public static Invite issue(long collectionId, MemberRole role, long createdBy, Instant now) {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new Invite(null, collectionId, token, role, createdBy, now, null);
    }

    public Invite revoke(Instant now) {
        return isActive() ? new Invite(id, collectionId, token, role, createdBy, createdAt, now) : this;
    }

    public boolean isActive() {
        return revokedAt == null;
    }
}
