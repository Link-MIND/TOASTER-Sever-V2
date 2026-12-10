package com.app.toaster.share.domain;

import com.app.toaster.common.error.BusinessException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Objects;

/**
 * 공용 컬렉션 초대 링크. 토큰을 아는 사람은 누구나 role 권한으로 참여할 수 있다 (카톡/X 공유용).
 * 링크가 퍼져도 영원히 쓰이지 않도록 {@link #TTL} 뒤에 만료된다. 계속 초대하려면 방장이 다시 만든다.
 */
public record Invite(Long id, long collectionId, String token, MemberRole role, long createdBy, Instant createdAt,
                     Instant expiresAt, Instant revokedAt) {

    public static final Duration TTL = Duration.ofDays(7);

    private static final SecureRandom RANDOM = new SecureRandom();

    public Invite {
        Objects.requireNonNull(token);
        Objects.requireNonNull(role);
        Objects.requireNonNull(expiresAt);
        if (role == MemberRole.OWNER) {
            throw new BusinessException(ShareErrorCode.INVALID_INVITE_ROLE);
        }
    }

    public static Invite issue(long collectionId, MemberRole role, long createdBy, Instant now) {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new Invite(null, collectionId, token, role, createdBy, now, now.plus(TTL), null);
    }

    public Invite revoke(Instant now) {
        return isRevoked() ? this : new Invite(id, collectionId, token, role, createdBy, createdAt, expiresAt, now);
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    /** 이 링크로 지금 참여할 수 있는가 (끄지 않았고 만료 전) */
    public boolean isUsableAt(Instant now) {
        return !isRevoked() && now.isBefore(expiresAt);
    }
}
