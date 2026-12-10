package com.app.toaster.link.domain;

import com.app.toaster.common.url.LinkUrl;
import com.app.toaster.common.error.BusinessException;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;

/**
 * 사용자가 저장한 링크 (구 Toast). 삭제는 톰스톤(deletedAt)으로 남겨 다른 기기가 동기화할 수 있게 한다.
 *
 * @param title         사용자가 직접 지정한 제목. null 이면 미리보기(OG) 제목을 보여준다.
 * @param collectionIds 담긴 컬렉션들 (M:N). 소속이 바뀌어도 updatedAt 이 올라가 동기화 피드에 실린다.
 */
public record Link(
        Long id,
        long ownerId,
        LinkUrl url,
        String title,
        Set<Long> collectionIds,
        Instant readAt,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {

    public static final int MAX_COLLECTIONS = 20;
    private static final int MAX_TITLE_LENGTH = 200;

    public Link {
        Objects.requireNonNull(url);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
        collectionIds = collectionIds == null ? Set.of() : Set.copyOf(collectionIds);
        if (collectionIds.size() > MAX_COLLECTIONS) {
            throw new BusinessException(LinkErrorCode.TOO_MANY_COLLECTIONS);
        }
    }

    public static Link save(long ownerId, LinkUrl url, String title, Set<Long> collectionIds, Instant now) {
        return new Link(null, ownerId, url, title == null ? null : validTitle(title), collectionIds, null, now, now, null);
    }

    public Link rename(String newTitle, Instant now) {
        return new Link(id, ownerId, url, validTitle(newTitle), collectionIds, readAt, createdAt, now, deletedAt);
    }

    public Link markRead(Instant now) {
        return isRead() ? this : new Link(id, ownerId, url, title, collectionIds, now, createdAt, now, deletedAt);
    }

    public Link markUnread(Instant now) {
        return isRead() ? new Link(id, ownerId, url, title, collectionIds, null, createdAt, now, deletedAt) : this;
    }

    /**
     * 담긴 컬렉션을 통째로 바꾼다.
     */
    public Link assignTo(Set<Long> newCollectionIds, Instant now) {
        Set<Long> next = Set.copyOf(newCollectionIds);
        return next.equals(collectionIds) ? this
                : new Link(id, ownerId, url, title, next, readAt, createdAt, now, deletedAt);
    }

    /**
     * 삭제하면 컬렉션에서도 빠진다 (컬렉션별 개수에 잡히지 않게).
     */
    public Link delete(Instant now) {
        return isDeleted() ? this : new Link(id, ownerId, url, title, Set.of(), readAt, createdAt, now, now);
    }

    public boolean isOwnedBy(long userId) {
        return ownerId == userId;
    }

    public boolean isRead() {
        return readAt != null;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    private static String validTitle(String title) {
        String stripped = title == null ? "" : title.strip();
        if (stripped.isEmpty() || stripped.length() > MAX_TITLE_LENGTH) {
            throw new BusinessException(LinkErrorCode.INVALID_TITLE);
        }
        return stripped;
    }
}
