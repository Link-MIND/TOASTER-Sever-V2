package com.app.toaster.common.sync;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

/**
 * (updatedAt, id) 복합 커서. 같은 시각에 바뀐 링크가 여러 개여도 빠짐없이 넘길 수 있다.
 * 클라이언트에는 불투명 문자열로 준다.
 */
public record SyncCursor(Instant updatedAt, long id) {

    public static final SyncCursor INITIAL = new SyncCursor(Instant.EPOCH, 0);

    public static SyncCursor decode(String encoded) {
        if (encoded == null || encoded.isBlank()) {
            return INITIAL;
        }
        try {
            String raw = new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8);
            String[] parts = raw.split(":", 2);
            Instant updatedAt = Instant.EPOCH.plus(Long.parseLong(parts[0]), ChronoUnit.MICROS);
            return new SyncCursor(updatedAt, Long.parseLong(parts[1]));
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            throw new BusinessException(CommonErrorCode.INVALID_CURSOR);
        }
    }

    public String encode() {
        String raw = ChronoUnit.MICROS.between(Instant.EPOCH, updatedAt) + ":" + id;
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }
}
