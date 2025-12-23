package com.app.toaster.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * 통합 테스트에서 시간을 앞으로만 돌릴 수 있는 시계 (예: 7일 뒤 토스트가 타는지).
 * 컨텍스트를 공유하는 모든 통합 테스트에 영향을 주므로 뒤로는 돌리지 않는다.
 */
public class MutableClock extends Clock {

    private final Clock base = Clock.tick(Clock.systemUTC(), Duration.ofNanos(1_000));
    private volatile Duration offset = Duration.ZERO;

    public void advance(Duration duration) {
        if (duration.isNegative()) {
            throw new IllegalArgumentException("시간은 앞으로만 돌린다");
        }
        offset = offset.plus(duration);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return base.instant().plus(offset);
    }
}
