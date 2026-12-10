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
        if (added.computeIfAbsent(userId, id -> new AtomicInteger()).incrementAndGet() > MAX_ITEMS_PER_HOUR) {
            throw new BusinessException(CommonErrorCode.TOO_MANY_REQUESTS);
        }
    }
}
