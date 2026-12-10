package com.app.toaster.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class SessionTest {

    private static final Instant NOW = Instant.parse("2026-10-29T00:00:00Z");

    @Test
    void expiresExactlyAtExpiry() {
        Session session = Session.open(1L, 10L, "hash", NOW);

        assertThat(session.isExpired(NOW.minusSeconds(1))).isFalse();
        assertThat(session.isExpired(NOW)).isTrue();
    }

    @Test
    void rotateKeepsIdentityAndReplacesToken() {
        Session session = new Session(5L, 1L, 10L, "old", NOW);

        Session rotated = session.rotate("new", NOW.plusSeconds(10));

        assertThat(rotated.id()).isEqualTo(5L);
        assertThat(rotated.deviceId()).isEqualTo(10L);
        assertThat(rotated.refreshTokenHash()).isEqualTo("new");
    }

    @Test
    void refreshTokenIsStoredOnlyAsHash() {
        RefreshToken token = RefreshToken.generate();

        assertThat(token.hash()).hasSize(64).isNotEqualTo(token.value());
        assertThat(RefreshToken.generate().value()).isNotEqualTo(token.value());
    }
}
