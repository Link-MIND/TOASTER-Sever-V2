package com.app.toaster.collection.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.app.toaster.common.error.BusinessException;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class CollectionTest {

    private static final Instant T0 = Instant.parse("2026-10-29T00:00:00Z");
    private static final Instant T1 = T0.plusSeconds(60);

    private final Collection collection = new Collection(1L, 1L, "개발", 0, null, T0, T0, null);

    @Test
    void titleIsStrippedAndLimitedToThirtyChars() {
        assertThat(Collection.create(1L, "  여행  ", 0, T0).title()).isEqualTo("여행");
        assertThat(Collection.create(1L, "가".repeat(30), 0, T0).title()).hasSize(30);
        assertThatThrownBy(() -> Collection.create(1L, "가".repeat(31), 0, T0))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> Collection.create(1L, "   ", 0, T0))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void changesBumpUpdatedAtAndNoOpsKeepInstance() {
        assertThat(collection.rename("개발", T1)).isSameAs(collection);
        assertThat(collection.moveTo(0, T1)).isSameAs(collection);
        assertThat(collection.rename("공부", T1).updatedAt()).isEqualTo(T1);
        assertThat(collection.moveTo(3, T1).sortOrder()).isEqualTo(3);
        assertThat(collection.open(T1)).satisfies(opened -> {
            assertThat(opened.lastOpenedAt()).isEqualTo(T1);
            assertThat(opened.updatedAt()).isEqualTo(T1);
        });
        assertThat(collection.delete(T1).isDeleted()).isTrue();
    }

    @Test
    void recentlyOpenedPutsNeverOpenedLastThenFallsBackToSortOrder() {
        Collection neverOpenedFirst = new Collection(1L, 1L, "a", 0, null, T0, T0, null);
        Collection openedLongAgo = new Collection(2L, 1L, "b", 1, T0, T0, T0, null);
        Collection openedJustNow = new Collection(3L, 1L, "c", 2, T1, T0, T1, null);
        Collection neverOpenedSecond = new Collection(4L, 1L, "d", 3, null, T0, T0, null);

        List<Collection> sorted = List.of(neverOpenedSecond, openedLongAgo, neverOpenedFirst, openedJustNow).stream()
                .sorted(Collection.BY_RECENTLY_OPENED)
                .toList();

        assertThat(sorted).extracting(Collection::id).containsExactly(3L, 2L, 1L, 4L);
    }
}
