package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

/**
 * 로그인 없이 계정을 만들 수 있으니 같은 IP 에서 한 시간에 만들 수 있는 게스트 수를 막는다 (서버 한 대라 메모리로 충분).
 * 회사·학교·통신사 NAT 뒤 여러 사람을 생각해 넉넉하게 둔다. IP 는 nginx 가 넘긴 X-Forwarded-For (server.forward-headers-strategy).
 */
@Component
class GuestSignUpLimiter {

    static final int MAX_PER_HOUR = 20;
    private static final int MAX_TRACKED = 10_000;

    private final Clock clock;
    private final Map<String, AtomicInteger> counts = new ConcurrentHashMap<>();
    private volatile long window = -1;

    GuestSignUpLimiter(Clock clock) {
        this.clock = clock;
    }

    void acquire(HttpServletRequest request) {
        long hour = clock.millis() / 3_600_000L;
        if (hour != window) {
            synchronized (this) {
                if (hour != window) {
                    counts.clear();
                    window = hour;
                }
            }
        }
        if (counts.size() > MAX_TRACKED) {
            counts.clear();
        }
        if (counts.computeIfAbsent(request.getRemoteAddr(), ip -> new AtomicInteger()).incrementAndGet() > MAX_PER_HOUR) {
            throw new BusinessException(CommonErrorCode.TOO_MANY_REQUESTS);
        }
    }
}
