package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.share.application.port.out.UserAccountPort;
import com.app.toaster.share.domain.ShareErrorCode;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

/**
 * 공용 컬렉션으로 링크가 퍼지는 일(만들기·초대·올리기)을 막는 문.
 * <ul>
 *   <li>게스트(소셜 계정 없음)는 못 한다: 버리고 새로 만들기 쉬운 계정이라 스팸·악성 링크를 막을 수 없다. 참여·읽기는 된다.</li>
 *   <li>한 사람이 한 시간에 올릴 수 있는 링크 수를 제한한다 (알림 폭탄 방지). 서버 한 대라 메모리로 센다.</li>
 * </ul>
 */
@Component
class SpreadGuard {

    static final int MAX_ITEMS_PER_HOUR = 30;
    private static final int MAX_TRACKED = 10_000;

    private final UserAccountPort userAccountPort;
    private final Clock clock;
    private final Map<Long, AtomicInteger> added = new ConcurrentHashMap<>();
    private volatile long window = -1;

    SpreadGuard(UserAccountPort userAccountPort, Clock clock) {
        this.userAccountPort = userAccountPort;
        this.clock = clock;
    }

    void requireSocialAccount(long userId) {
        if (userAccountPort.isGuest(userId)) {
            throw new BusinessException(ShareErrorCode.SOCIAL_ACCOUNT_REQUIRED);
        }
    }

    /** 게스트가 아니고, 이번 한 시간 동안 올린 링크가 한도 안이어야 한다 */
    void acquireItemAdd(long userId) {
        requireSocialAccount(userId);
        if (counter(userId).incrementAndGet() > MAX_ITEMS_PER_HOUR) {
            throw new BusinessException(CommonErrorCode.TOO_MANY_REQUESTS);
        }
    }

    /**
     * 여러 개를 한 번에 (내 링크 넣기). 이번 한 시간에 남은 수보다 많으면 하나도 세지 않고
     * 429 IMPORT_LIMIT_EXCEEDED 에 남은 수(remaining)를 실어 거절한다.
     */
    void acquireItemAdds(long userId, int count) {
        requireSocialAccount(userId);
        AtomicInteger counter = counter(userId);
        while (true) {
            int used = counter.get();
            if (used + count > MAX_ITEMS_PER_HOUR) {
                throw new BusinessException(ShareErrorCode.IMPORT_LIMIT_EXCEEDED,
                        Map.of("remaining", Math.max(0, MAX_ITEMS_PER_HOUR - used)));
            }
            if (counter.compareAndSet(used, used + count)) {
                return;
            }
        }
    }

    private AtomicInteger counter(long userId) {
        long hour = clock.millis() / 3_600_000L;
        if (hour != window) {
            synchronized (this) {
                if (hour != window) {
                    added.clear();
                    window = hour;
                }
            }
        }
        if (added.size() > MAX_TRACKED) {
            added.clear();
        }
        return added.computeIfAbsent(userId, id -> new AtomicInteger());
    }
}
