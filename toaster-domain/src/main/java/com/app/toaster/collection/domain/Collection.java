package com.app.toaster.collection.domain;

import com.app.toaster.common.error.BusinessException;
import java.time.Instant;
import java.util.Comparator;
import java.util.Objects;

/**
 * 링크를 묶는 폴더 (구 Category). 어떤 링크가 담겼는지는 link 모듈이 관리한다.
 *
 * @param sortOrder    사용자가 직접 정한 순서 (작을수록 앞)
 * @param lastOpenedAt 최근 열어본 순 정렬용. 한 번도 안 열었으면 null
 */
public record Collection(
        Long id,
        long ownerId,
        String title,
        int sortOrder,
        Instant lastOpenedAt,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {

    /** 광고로 늘려도 넘을 수 없는 한도 */
    public static final int MAX_PER_USER = 200;
    /** 처음 만들 수 있는 개수. 리워드 광고를 보면 {@link #SLOTS_PER_REWARD} 개씩 늘어난다 */
    public static final int BASE_LIMIT = 10;
    public static final int SLOTS_PER_REWARD = 5;
    private static final int MAX_TITLE_LENGTH = 30;

    public static final Comparator<Collection> BY_SORT_ORDER =
            Comparator.comparingInt(Collection::sortOrder).thenComparing(Collection::id);

    public static final Comparator<Collection> BY_RECENTLY_OPENED =
            Comparator.comparing(Collection::lastOpenedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(BY_SORT_ORDER);

    public Collection {
        Objects.requireNonNull(title);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
    }

    /**
     * 광고로 받은 칸까지 더한 한도. 이미 이보다 많이 가진 사람(한도가 생기기 전 사용자)의 컬렉션은 그대로 두고, 새로 만들 때만 막는다.
     */
    public static int limitWith(int bonusSlots) {
        return Math.min(MAX_PER_USER, BASE_LIMIT + Math.max(0, bonusSlots));
    }

    public static Collection create(long ownerId, String title, int sortOrder, Instant now) {
        return new Collection(null, ownerId, normalizeTitle(title), sortOrder, null, now, now, null);
    }

    /**
     * 비교·중복 검사에 쓰는 정규화된 제목. 앞뒤 공백만 제거한다.
     */
    public static String normalizeTitle(String title) {
        String stripped = title == null ? "" : title.strip();
        if (stripped.isEmpty() || stripped.length() > MAX_TITLE_LENGTH) {
            throw new BusinessException(CollectionErrorCode.INVALID_TITLE);
        }
        return stripped;
    }

    public Collection rename(String newTitle, Instant now) {
        String normalized = normalizeTitle(newTitle);
        return normalized.equals(title) ? this
                : new Collection(id, ownerId, normalized, sortOrder, lastOpenedAt, createdAt, now, deletedAt);
    }

    public Collection moveTo(int newSortOrder, Instant now) {
        return newSortOrder == sortOrder ? this
                : new Collection(id, ownerId, title, newSortOrder, lastOpenedAt, createdAt, now, deletedAt);
    }

    /**
     * 열어본 시각도 다른 기기의 "최근 열어본 순" 에 반영되도록 updatedAt 을 올린다.
     */
    public Collection open(Instant now) {
        return new Collection(id, ownerId, title, sortOrder, now, createdAt, now, deletedAt);
    }

    public Collection delete(Instant now) {
        return isDeleted() ? this : new Collection(id, ownerId, title, sortOrder, lastOpenedAt, createdAt, now, now);
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
