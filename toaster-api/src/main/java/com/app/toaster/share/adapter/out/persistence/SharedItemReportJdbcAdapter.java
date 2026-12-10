package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.share.application.port.out.SharedItemReportPort;
import com.app.toaster.share.domain.ReportReason;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class SharedItemReportJdbcAdapter implements SharedItemReportPort {

    private final JdbcClient jdbc;

    SharedItemReportJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean add(long itemId, long reporterId, ReportReason reason, Instant now) {
        boolean exists = jdbc.sql("SELECT count(*) FROM shared_item_reports WHERE item_id = ? AND reporter_id = ?")
                .params(itemId, reporterId).query(Long.class).single() > 0;
        if (exists) {
            return false;
        }
        try {
            jdbc.sql("INSERT INTO shared_item_reports (item_id, reporter_id, reason, created_at) VALUES (?, ?, ?, ?)")
                    .params(itemId, reporterId, reason.name(), OffsetDateTime.ofInstant(now, ZoneOffset.UTC))
                    .update();
            return true;
        } catch (DuplicateKeyException e) {   // 두 번 누름이 동시에 온 경우
            return false;
        }
    }

    @Override
    public int countReporters(long itemId) {
        return jdbc.sql("SELECT count(*) FROM shared_item_reports WHERE item_id = ?")
                .param(itemId).query(Long.class).single().intValue();
    }

    @Override
    public void deleteAllByReporter(long reporterId) {
        jdbc.sql("DELETE FROM shared_item_reports WHERE reporter_id = ?").param(reporterId).update();
    }
}
