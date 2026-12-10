package com.app.toaster.common.sync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.app.toaster.common.error.BusinessException;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class SyncCursorTest {

    @Test
    void roundTripsWithMicrosecondPrecision() {
        SyncCursor cursor = new SyncCursor(Instant.parse("2026-10-29T01:02:03.123456Z"), 42);

        assertThat(SyncCursor.decode(cursor.encode())).isEqualTo(cursor);
    }

    @Test
    void emptyMeansFromTheBeginning() {
        assertThat(SyncCursor.decode(null)).isEqualTo(SyncCursor.INITIAL);
        assertThat(SyncCursor.decode("")).isEqualTo(SyncCursor.INITIAL);
    }

    @Test
    void rejectsGarbage() {
        assertThatThrownBy(() -> SyncCursor.decode("not-a-cursor!!")).isInstanceOf(BusinessException.class);
    }
}
