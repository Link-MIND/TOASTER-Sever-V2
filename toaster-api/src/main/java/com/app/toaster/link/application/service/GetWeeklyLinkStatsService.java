package com.app.toaster.link.application.service;

import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase;
import com.app.toaster.link.application.port.out.LinkPort;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetWeeklyLinkStatsService implements GetWeeklyLinkStatsUseCase {

    private final LinkPort linkPort;
    private final Clock clock;

    GetWeeklyLinkStatsService(LinkPort linkPort, Clock clock) {
        this.linkPort = linkPort;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public WeeklyLinkStats getWeeklyStats(long ownerId, ZoneId zone) {
        Instant weekStart = ZonedDateTime.now(clock.withZone(zone))
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .toLocalDate()
                .atStartOfDay(zone)
                .toInstant();
        SavedAndRead counts = linkPort.countSince(ownerId, weekStart);
        return new WeeklyLinkStats(weekStart, counts.saved(), counts.read());
    }
}
