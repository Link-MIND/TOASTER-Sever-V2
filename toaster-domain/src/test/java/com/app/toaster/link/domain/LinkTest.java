package com.app.toaster.link.domain;

import com.app.toaster.common.url.LinkUrl;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.app.toaster.common.error.BusinessException;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class LinkTest {

    private static final Instant T0 = Instant.parse("2026-10-29T00:00:00Z");
    private static final Instant T1 = T0.plusSeconds(60);

    private final Link link = Link.save(1L, new LinkUrl("https://example.com"), null, Set.of(), T0);

    @Test
    void newLinkIsUnreadActiveAndUnassigned() {
        assertThat(link.isRead()).isFalse();
        assertThat(link.isDeleted()).isFalse();
        assertThat(link.title()).isNull();
        assertThat(link.collectionIds()).isEmpty();
        assertThat(link.updatedAt()).isEqualTo(T0);
    }

    @Test
    void stateChangesBumpUpdatedAtForSync() {
        assertThat(link.rename("  제목  ", T1)).satisfies(renamed -> {
            assertThat(renamed.title()).isEqualTo("제목");
            assertThat(renamed.updatedAt()).isEqualTo(T1);
        });
        assertThat(link.markRead(T1).readAt()).isEqualTo(T1);
        assertThat(link.assignTo(Set.of(1L, 2L), T1)).satisfies(assigned -> {
            assertThat(assigned.collectionIds()).containsExactlyInAnyOrder(1L, 2L);
            assertThat(assigned.updatedAt()).isEqualTo(T1);
        });
    }

    @Test
    void deletingRemovesFromAllCollections() {
        Link deleted = link.assignTo(Set.of(1L), T0).delete(T1);

        assertThat(deleted.isDeleted()).isTrue();
        assertThat(deleted.collectionIds()).isEmpty();
        assertThat(deleted.updatedAt()).isEqualTo(T1);
    }

    @Test
    void noOpChangesKeepSameInstance() {
        assertThat(link.markUnread(T1)).isSameAs(link);
        Link assigned = link.assignTo(Set.of(1L), T1);
        assertThat(assigned.assignTo(Set.of(1L), T1.plusSeconds(1))).isSameAs(assigned);
        Link read = link.markRead(T1);
        assertThat(read.markRead(T1.plusSeconds(1))).isSameAs(read);
    }

    @Test
    void atMostTwentyCollections() {
        Set<Long> twenty = LongStream.rangeClosed(1, 20).boxed().collect(Collectors.toSet());
        Set<Long> twentyOne = LongStream.rangeClosed(1, 21).boxed().collect(Collectors.toSet());

        assertThat(link.assignTo(twenty, T1).collectionIds()).hasSize(20);
        assertThatThrownBy(() -> link.assignTo(twentyOne, T1))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).errorCode())
                .isEqualTo(LinkErrorCode.TOO_MANY_COLLECTIONS);
    }

    @Test
    void rejectsBlankOrTooLongTitle() {
        assertThatThrownBy(() -> link.rename(" ", T1)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> link.rename("a".repeat(201), T1)).isInstanceOf(BusinessException.class);
    }

    @Test
    void ownership() {
        assertThat(link.isOwnedBy(1L)).isTrue();
        assertThat(link.isOwnedBy(2L)).isFalse();
    }
}
