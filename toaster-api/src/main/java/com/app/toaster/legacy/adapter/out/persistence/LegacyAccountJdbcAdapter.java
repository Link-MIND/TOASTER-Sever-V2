package com.app.toaster.legacy.adapter.out.persistence;

import com.app.toaster.legacy.application.port.out.LegacyAccountPort;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * legacy_user_map 은 이관 스크립트가 채우고 여기서는 읽거나 지우기만 해서 엔티티 없이 SQL 로 다룬다.
 */
@Component
class LegacyAccountJdbcAdapter implements LegacyAccountPort {

    private final JdbcClient jdbc;

    LegacyAccountJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Long> findUserId(String source, long legacyUserId) {
        return jdbc.sql("SELECT user_id FROM legacy_user_map WHERE source = ? AND legacy_user_id = ?")
                .params(source, legacyUserId)
                .query(Long.class)
                .optional();
    }

    @Override
    public boolean consumeRefreshToken(String source, long legacyUserId, String tokenHash) {
        return jdbc.sql("""
                        UPDATE legacy_user_map SET legacy_refresh_token_hash = NULL
                        WHERE source = ? AND legacy_user_id = ? AND legacy_refresh_token_hash = ?
                        """)
                .params(source, legacyUserId, tokenHash)
                .update() == 1;
    }

    @Override
    public void deleteAllOf(long userId) {
        jdbc.sql("DELETE FROM legacy_user_map WHERE user_id = ?").param(userId).update();
    }
}
