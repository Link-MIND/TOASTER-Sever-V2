package com.app.toaster.share.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.app.toaster.common.url.LinkUrl;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class SharedItemTest {

    private static final Instant T0 = Instant.parse("2026-10-29T00:00:00Z");
    private static final long ADDER = 1L;
    private static final long OTHER = 2L;

    private final SharedItem item = SharedItem.add(10L, new LinkUrl("https://a.com"), null, ADDER, T0);

    @Test
    void burnsExactlySevenDaysAfterAddedIfNobodyReadIt() {
        assertThat(item.burnsAt()).isEqualTo(T0.plus(Duration.ofDays(7)));
        assertThat(item.isBurnt(T0.plus(Duration.ofDays(7)).minusSeconds(1))).isFalse();
        assertThat(item.isBurnt(T0.plus(Duration.ofDays(7)))).isTrue();
    }

    @Test
    void adderReadingDoesNotSaveTheToast() {
        assertThat(item.readBy(ADDER, T0.plusSeconds(1))).isSameAs(item);
        assertThat(item.isBurnt(T0.plus(Duration.ofDays(8)))).isTrue();
    }

    @Test
    void anyOtherMemberReadingSavesItForever() {
        SharedItem read = item.readBy(OTHER, T0.plus(Duration.ofDays(3)));

        assertThat(read.firstReadAt()).isEqualTo(T0.plus(Duration.ofDays(3)));
        assertThat(read.isBurnt(T0.plus(Duration.ofDays(365)))).isFalse();
        assertThat(read.readBy(3L, T0.plus(Duration.ofDays(4)))).isSameAs(read);
    }

    @Test
    void readingBurntToastRevivesIt() {
        Instant afterBurn = T0.plus(Duration.ofDays(10));

        assertThat(item.isBurnt(afterBurn)).isTrue();
        assertThat(item.readBy(OTHER, afterBurn).isBurnt(afterBurn)).isFalse();
    }

    @Test
    void rekindleGivesAnotherSevenDaysOnlyWhenBurnt() {
        Instant afterBurn = T0.plus(Duration.ofDays(10));
        SharedItem rekindled = item.rekindle(afterBurn);

        assertThat(rekindled.isBurnt(afterBurn)).isFalse();
        assertThat(rekindled.burnsAt()).isEqualTo(afterBurn.plus(SharedItem.BURN_AFTER));
        assertThat(item.rekindle(T0.plusSeconds(1))).isSameAs(item);
    }

    @Test
    void onlyAdderOrOwnerCanDelete() {
        assertThat(item.canBeDeletedBy(ADDER, MemberRole.EDITOR)).isTrue();
        assertThat(item.canBeDeletedBy(OTHER, MemberRole.OWNER)).isTrue();
        assertThat(item.canBeDeletedBy(OTHER, MemberRole.EDITOR)).isFalse();
        assertThat(item.canBeDeletedBy(OTHER, MemberRole.VIEWER)).isFalse();
    }
}
