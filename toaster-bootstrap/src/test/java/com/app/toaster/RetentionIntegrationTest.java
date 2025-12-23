package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.app.toaster.identity.application.port.in.PurgeExpiredSessionsUseCase;
import com.app.toaster.reward.application.port.in.PurgeOldRewardTicketsUseCase;
import com.app.toaster.share.application.port.in.PurgeOldToastAlertsUseCase;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

/**
 * 매일 새벽 정리 작업. 스케줄러는 테스트에서 꺼져 있으므로 유스케이스를 직접 부른다.
 */
class RetentionIntegrationTest extends IntegrationTestSupport {

    @Autowired
    PurgeExpiredSessionsUseCase purgeExpiredSessionsUseCase;

    @Autowired
    PurgeOldRewardTicketsUseCase purgeOldRewardTicketsUseCase;

    @Autowired
    PurgeOldToastAlertsUseCase purgeOldToastAlertsUseCase;

    @Test
    void expiredSessionsAreDeletedButLiveOnesStay() throws Exception {
        long expiredUser = userId(access(signIn("retention-1", "ios-retention-1", "IOS")));
        long liveUser = userId(access(signIn("retention-2", "ios-retention-2", "IOS")));
        jdbc.sql("UPDATE sessions SET expires_at = ? WHERE user_id = ?")
                .params(utc(clock.instant().minusSeconds(1)), expiredUser).update();

        purgeExpiredSessionsUseCase.purgeExpired();

        assertThat(count("select count(*) from sessions where user_id = ?", expiredUser)).isZero();
        assertThat(count("select count(*) from sessions where user_id = ?", liveUser)).isEqualTo(1);
        assertThat(count("select count(*) from devices where user_id = ?", expiredUser)).isEqualTo(1);   // 기기는 남는다
    }

    @Test
    void rewardTicketsOlderThan30DaysAreDeleted() {
        Instant now = clock.instant();
        insertTicket("retention-old-ticket", 9_001L, now.minus(Duration.ofDays(31)));
        insertTicket("retention-new-ticket", 9_001L, now.minus(Duration.ofDays(29)));

        purgeOldRewardTicketsUseCase.purgeOld();

        assertThat(ticketExists("retention-old-ticket")).isFalse();
        assertThat(ticketExists("retention-new-ticket")).isTrue();
    }

    @Test
    void toastAlertsBurnedMoreThan30DaysAgoAreDeleted() {
        Instant now = clock.instant();
        long oldItem = insertItem(now.minus(Duration.ofDays(31)));
        long recentItem = insertItem(now.minus(Duration.ofDays(1)));

        purgeOldToastAlertsUseCase.purgeOld();

        assertThat(count("select count(*) from shared_item_alerts where item_id = ?", oldItem)).isZero();
        assertThat(count("select count(*) from shared_item_alerts where item_id = ?", recentItem)).isEqualTo(1);
        assertThat(count("select count(*) from shared_items where id = ?", oldItem)).isEqualTo(1);   // 아이템은 그대로
    }

    private long userId(String token) throws Exception {
        return JsonPath.<Integer>read(perform(get("/api/v1/users/me"), token, null), "$.userId");
    }

    private void insertTicket(String token, long userId, Instant createdAt) {
        jdbc.sql("INSERT INTO reward_tickets (token, user_id, action, status, created_at) VALUES (?, ?, 'REVIVE_TOAST', 'PENDING', ?)")
                .params(token, userId, utc(createdAt)).update();
    }

    private boolean ticketExists(String token) {
        return jdbc.sql("select count(*) from reward_tickets where token = ?").param(token).query(Long.class).single() > 0;
    }

    /** 공용 아이템 하나와 그 BURNT 알림 기록을 만든다 */
    private long insertItem(Instant burnsAt) {
        Instant now = clock.instant();
        KeyHolder collection = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO shared_collections (owner_id, title, created_at, updated_at) VALUES (9001, '정리', ?, ?)")
                .params(utc(now), utc(now)).update(collection, "id");
        long collectionId = collection.getKeyAs(Long.class);
        KeyHolder item = new GeneratedKeyHolder();
        jdbc.sql("""
                        INSERT INTO shared_items (collection_id, url, title, added_by, added_at, burns_at, updated_at)
                        VALUES (?, 'https://example.com/retention', NULL, 9001, ?, ?, ?)
                        """)
                .params(collectionId, utc(burnsAt.minus(Duration.ofDays(7))), utc(burnsAt), utc(now))
                .update(item, "id");
        long itemId = item.getKeyAs(Long.class);
        jdbc.sql("INSERT INTO shared_item_alerts (item_id, kind, burns_at, sent_at) VALUES (?, 'BURNT', ?, ?)")
                .params(itemId, utc(burnsAt), utc(burnsAt)).update();
        return itemId;
    }

    private static OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
