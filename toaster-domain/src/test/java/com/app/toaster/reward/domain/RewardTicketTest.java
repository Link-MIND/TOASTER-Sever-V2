package com.app.toaster.reward.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.app.toaster.common.error.BusinessException;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RewardTicketTest {

    private static final Instant NOW = Instant.parse("2026-10-30T01:00:00Z");

    @Test
    void cannotCompleteBeforeAdMobConfirms() {
        RewardTicket ticket = RewardTicket.issue("t", 1L, RewardAction.ADD_COLLECTION_SLOTS, null, null, NOW);

        assertThatThrownBy(() -> ticket.complete(NOW.plusSeconds(5)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).errorCode())
                .isEqualTo(RewardErrorCode.REWARD_NOT_VERIFIED);
    }

    @Test
    void earnThenCompleteOnceAndKeepFirstTransaction() {
        RewardTicket earned = RewardTicket.issue("t", 1L, RewardAction.ADD_COLLECTION_SLOTS, null, null, NOW)
                .earn("tx-1", NOW.plusSeconds(30));

        assertThat(earned.earn("tx-2", NOW.plusSeconds(40))).isSameAs(earned);   // AdMob 이 다시 보내도 그대로
        RewardTicket completed = earned.complete(NOW.plusSeconds(60));
        assertThat(completed.isCompleted()).isTrue();
        assertThat(completed.transactionId()).isEqualTo("tx-1");
        assertThat(completed.complete(NOW.plusSeconds(90))).isSameAs(completed);
    }

    @Test
    void watchAndRedeemWindowsExpire() {
        RewardTicket ticket = RewardTicket.issue("t", 1L, RewardAction.ADD_COLLECTION_SLOTS, null, null, NOW);
        assertThatThrownBy(() -> ticket.earn("tx", NOW.plus(RewardTicket.WATCH_WINDOW).plusSeconds(1)))
                .isInstanceOf(BusinessException.class);

        RewardTicket earned = ticket.earn("tx", NOW.plusSeconds(10));
        assertThatThrownBy(() -> earned.complete(NOW.plus(RewardTicket.REDEEM_WINDOW).plus(Duration.ofMinutes(1))))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void toastRewardsNeedATargetAndOthersMustNotHaveOne() {
        assertThatThrownBy(() -> RewardTicket.issue("t", 1L, RewardAction.REVIVE_BURNT_TOAST, null, null, NOW))
                .isInstanceOf(BusinessException.class);
        assertThat(RewardTicket.issue("t", 1L, RewardAction.ADD_COLLECTION_SLOTS, 3L, 4L, NOW).itemId()).isNull();
    }
}
