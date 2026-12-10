package com.app.toaster.share.domain;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.url.LinkUrl;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * 공용 컬렉션에 올라온 링크 ("토스트").
 *
 * <p>올라온 뒤 {@link #BURN_AFTER} 동안 올린 사람 외에 아무도 읽지 않으면 탄다 — 컬렉션 전체 기준.
 * 한 명이라도 읽으면 영구히 유지된다. 탄 토스트도 누군가 읽거나 다시 올리면 되살아난다.
 *
 * @param addedBy     올린 사람. 탈퇴하면 null
 * @param burnsAt     이 시각까지 아무도 안 읽으면 탄다
 * @param firstReadAt 올린 사람 외의 멤버가 처음 읽은 시각
 */
public record SharedItem(
        Long id,
        long collectionId,
        LinkUrl url,
        String title,
        Long addedBy,
        Instant addedAt,
        Instant burnsAt,
        Instant firstReadAt,
        Instant updatedAt,
        Instant deletedAt
) {

    public static final Duration BURN_AFTER = Duration.ofDays(7);
    private static final int MAX_TITLE_LENGTH = 200;

    public SharedItem {
        Objects.requireNonNull(url);
        Objects.requireNonNull(addedAt);
        Objects.requireNonNull(burnsAt);
        Objects.requireNonNull(updatedAt);
    }

    public static SharedItem add(long collectionId, LinkUrl url, String title, long addedBy, Instant now) {
        return new SharedItem(null, collectionId, url, title == null ? null : validTitle(title), addedBy,
                now, now.plus(BURN_AFTER), null, now, null);
    }

    public boolean isBurnt(Instant now) {
        return firstReadAt == null && !now.isBefore(burnsAt);
    }

    /**
     * 올린 사람 본인의 읽음은 토스트를 지키지 못한다 (자기가 이미 본 링크를 올리는 것이므로).
     */
    public SharedItem readBy(long userId, Instant now) {
        if (firstReadAt != null || Objects.equals(addedBy, userId)) {
            return this;
        }
        return new SharedItem(id, collectionId, url, title, addedBy, addedAt, burnsAt, now, now, deletedAt);
    }

    /**
     * 탄 토스트를 다시 올렸을 때: 지금부터 다시 BURN_AFTER 동안 기회를 준다.
     */
    public SharedItem rekindle(Instant now) {
        return isBurnt(now)
                ? new SharedItem(id, collectionId, url, title, addedBy, addedAt, now.plus(BURN_AFTER), null, now, deletedAt)
                : this;
    }

    /**
     * 리워드 광고 보상: 탔든 곧 타든 지금부터 다시 {@link #BURN_AFTER} 동안 기회를 준다.
     * 이미 누가 읽어 지켜진 토스트는 그대로 둔다 (광고를 보는 사이 지켜졌을 수 있다).
     */
    public SharedItem keepAlive(Instant now) {
        return firstReadAt != null ? this
                : new SharedItem(id, collectionId, url, title, addedBy, addedAt, now.plus(BURN_AFTER), null, now, deletedAt);
    }

    public boolean isSaved() {
        return firstReadAt != null;
    }

    public boolean canBeDeletedBy(long userId, MemberRole role) {
        return role.canManage() || Objects.equals(addedBy, userId);
    }

    public SharedItem delete(Instant now) {
        return isDeleted() ? this
                : new SharedItem(id, collectionId, url, title, addedBy, addedAt, burnsAt, firstReadAt, now, now);
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    private static String validTitle(String title) {
        String stripped = title.strip();
        if (stripped.isEmpty() || stripped.length() > MAX_TITLE_LENGTH) {
            throw new BusinessException(ShareErrorCode.INVALID_ITEM_TITLE);
        }
        return stripped;
    }
}
