package com.app.toaster.collection.adapter.out.persistence;

import com.app.toaster.collection.application.port.out.CollectionQuotaPort;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class CollectionQuotaJdbcAdapter implements CollectionQuotaPort {

    private final JdbcClient jdbc;

    CollectionQuotaJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public int bonusOf(long ownerId) {
        return jdbc.sql("SELECT bonus FROM collection_slot_bonus WHERE owner_id = ?")
                .param(ownerId)
                .query(Integer.class)
                .optional()
                .orElse(0);
    }

    @Override
    public void addBonus(long ownerId, int slots, Instant now) {
        int updated = jdbc.sql("UPDATE collection_slot_bonus SET bonus = bonus + ?, updated_at = ? WHERE owner_id = ?")
                .params(slots, now.atOffset(ZoneOffset.UTC), ownerId)
                .update();
        if (updated == 0) {
            jdbc.sql("INSERT INTO collection_slot_bonus (owner_id, bonus, updated_at) VALUES (?, ?, ?)")
                    .params(ownerId, slots, now.atOffset(ZoneOffset.UTC))
                    .update();
        }
    }

    @Override
    public void deleteBonus(long ownerId) {
        jdbc.sql("DELETE FROM collection_slot_bonus WHERE owner_id = ?").param(ownerId).update();
    }
}
