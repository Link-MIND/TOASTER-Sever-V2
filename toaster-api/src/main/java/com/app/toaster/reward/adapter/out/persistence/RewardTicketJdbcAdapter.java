package com.app.toaster.reward.adapter.out.persistence;

import com.app.toaster.reward.application.port.out.RewardTicketPort;
import com.app.toaster.reward.domain.RewardAction;
import com.app.toaster.reward.domain.RewardTicket;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class RewardTicketJdbcAdapter implements RewardTicketPort {

    private static final String COLUMNS =
            "token, user_id, action, collection_id, item_id, status, transaction_id, created_at, earned_at, completed_at";

    private final JdbcClient jdbc;

    RewardTicketJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<RewardTicket> findByToken(String token) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM reward_tickets WHERE token = ?")
                .param(token)
                .query(RewardTicketJdbcAdapter::map)
                .optional();
    }

    @Override
    public boolean existsByTransactionId(String transactionId) {
        return jdbc.sql("SELECT count(*) FROM reward_tickets WHERE transaction_id = ?")
                .param(transactionId)
                .query(Long.class)
                .single() > 0;
    }

    @Override
    public int countEarnedSince(long userId, Instant from) {
        return jdbc.sql("SELECT count(*) FROM reward_tickets WHERE user_id = ? AND earned_at >= ?")
                .params(userId, utc(from))
                .query(Long.class)
                .single()
                .intValue();
    }

    @Override
    public void insert(RewardTicket t) {
        jdbc.sql("INSERT INTO reward_tickets (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")
                .params(t.token(), t.userId(), t.action().name(), t.collectionId(), t.itemId(), t.status().name(),
                        t.transactionId(), utc(t.createdAt()), utc(t.earnedAt()), utc(t.completedAt()))
                .update();
    }

    @Override
    public int deleteCreatedBefore(Instant cutoff) {
        return jdbc.sql("DELETE FROM reward_tickets WHERE created_at < ?").param(utc(cutoff)).update();
    }

    @Override
    public boolean updateIf(RewardTicket.Status expected, RewardTicket t) {
        return jdbc.sql("""
                        UPDATE reward_tickets SET status = ?, transaction_id = ?, earned_at = ?, completed_at = ?
                        WHERE token = ? AND status = ?
                        """)
                .params(t.status().name(), t.transactionId(), utc(t.earnedAt()), utc(t.completedAt()),
                        t.token(), expected.name())
                .update() == 1;
    }

    private static RewardTicket map(ResultSet rs, int row) throws SQLException {
        return new RewardTicket(
                rs.getString("token"),
                rs.getLong("user_id"),
                RewardAction.valueOf(rs.getString("action")),
                rs.getObject("collection_id", Long.class),
                rs.getObject("item_id", Long.class),
                RewardTicket.Status.valueOf(rs.getString("status")),
                rs.getString("transaction_id"),
                instant(rs, "created_at"),
                instant(rs, "earned_at"),
                instant(rs, "completed_at"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    /** pgjdbc 는 Instant 를 직접 받지 않는다 */
    private static OffsetDateTime utc(Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }
}
