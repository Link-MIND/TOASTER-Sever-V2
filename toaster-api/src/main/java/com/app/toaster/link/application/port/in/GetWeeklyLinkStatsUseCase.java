package com.app.toaster.link.application.port.in;

import java.time.Instant;
import java.time.ZoneId;

/**
 * "이번 주에 링크를 얼마나 저장하고 읽었는지" (앱 홈의 열람 현황).
 */
public interface GetWeeklyLinkStatsUseCase {

    /**
     * @param zone 사용자 기기의 시간대. 이번 주는 이 시간대의 월요일 0시부터다.
     */
    WeeklyLinkStats getWeeklyStats(long ownerId, ZoneId zone);

    record SavedAndRead(long saved, long read) {
    }

    record WeeklyLinkStats(Instant weekStart, long saved, long read) {
    }
}
