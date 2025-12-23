package com.app.toaster.share.domain;

import com.app.toaster.common.error.BusinessException;
import java.time.Instant;
import java.util.Objects;

public record SharedCollection(Long id, long ownerId, String title, Instant createdAt, Instant updatedAt, Instant deletedAt) {

    public static final int MAX_MEMBERS = 100;
    public static final int MAX_ITEMS = 5000;
    private static final int MAX_TITLE_LENGTH = 30;

    public SharedCollection {
        Objects.requireNonNull(title);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
    }

    public static SharedCollection create(long ownerId, String title, Instant now) {
        return new SharedCollection(null, ownerId, validTitle(title), now, now, null);
    }

    public SharedCollection rename(String newTitle, Instant now) {
        return new SharedCollection(id, ownerId, validTitle(newTitle), createdAt, now, deletedAt);
    }

    public SharedCollection transferTo(long newOwnerId, Instant now) {
        return new SharedCollection(id, newOwnerId, title, createdAt, now, deletedAt);
    }

    public SharedCollection delete(Instant now) {
        return isDeleted() ? this : new SharedCollection(id, ownerId, title, createdAt, now, now);
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    private static String validTitle(String title) {
        String stripped = title == null ? "" : title.strip();
        if (stripped.isEmpty() || stripped.length() > MAX_TITLE_LENGTH) {
            throw new BusinessException(ShareErrorCode.INVALID_TITLE);
        }
        return stripped;
    }
}
