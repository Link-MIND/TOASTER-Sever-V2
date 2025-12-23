package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.share.SharedToastAlert.Kind;
import com.app.toaster.share.application.port.out.ToastAlertPort;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * 알림 작업 전용 조회. 여러 테이블을 건너 읽고 결과는 엔티티가 아니라 알림 재료라 SQL 로 다룬다.
 */
@Component
class ToastAlertJdbcAdapter implements ToastAlertPort {

    private final JdbcClient jdbc;

    ToastAlertJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<DueToast> findDue(Kind kind, Instant from, Instant to) {
        return jdbc.sql("""
                        SELECT i.id, i.collection_id, c.title AS collection_title, i.title, i.url, i.added_by, i.burns_at
                        FROM shared_items i
                        JOIN shared_collections c ON c.id = i.collection_id AND c.deleted_at IS NULL
                        WHERE i.deleted_at IS NULL
                          AND i.first_read_at IS NULL
                          AND i.burns_at > ? AND i.burns_at <= ?
                          AND NOT EXISTS (SELECT 1 FROM shared_item_alerts a
                                          WHERE a.item_id = i.id AND a.kind = ? AND a.burns_at = i.burns_at)
                        ORDER BY i.collection_id, i.burns_at, i.id
                        """)
                .params(utc(from), utc(to), kind.name())
                .query((rs, row) -> new DueToast(
                        rs.getLong("id"),
                        rs.getLong("collection_id"),
                        rs.getString("collection_title"),
                        rs.getString("title"),
                        rs.getString("url"),
                        rs.getObject("added_by", Long.class),
                        rs.getObject("burns_at", OffsetDateTime.class).toInstant()))
                .list();
    }

    @Override
    public void markSent(Kind kind, List<DueToast> toasts, Instant now) {
        for (DueToast toast : toasts) {
            jdbc.sql("INSERT INTO shared_item_alerts (item_id, kind, burns_at, sent_at) VALUES (?, ?, ?, ?)")
                    .params(toast.itemId(), kind.name(), utc(toast.burnsAt()), utc(now))
                    .update();
        }
    }

    @Override
    public int deleteBurnedBefore(Instant cutoff) {
        return jdbc.sql("DELETE FROM shared_item_alerts WHERE burns_at < ?").param(utc(cutoff)).update();
    }

    /** pgjdbc 는 Instant 를 직접 받지 않는다 */
    private static OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
