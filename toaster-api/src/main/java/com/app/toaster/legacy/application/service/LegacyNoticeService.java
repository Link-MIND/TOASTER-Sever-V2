package com.app.toaster.legacy.application.service;

import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase;
import com.app.toaster.legacy.application.service.LegacyProperties.Notice;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class LegacyNoticeService implements LegacyNoticeUseCase {

    private static final ZoneId LEGACY_ZONE = ZoneId.of("Asia/Seoul");
    /** 레거시 추천 사이트·링크 id 와 겹치지 않게 */
    private static final long NOTICE_ID = 9001;

    private final Notice notice;
    private final Clock clock;

    LegacyNoticeService(LegacyProperties properties, Clock clock) {
        this.notice = properties.notice();
        this.clock = clock;
    }

    @Override
    public List<RecommendSite> recommendSites() {
        return notice.enabled()
                ? List.of(new RecommendSite(NOTICE_ID, notice.title(), null, notice.imageUrlOrNull(), notice.linkUrl()))
                : List.of();
    }

    @Override
    public List<WeekLink> weekLinks() {
        return notice.enabled()
                ? List.of(new WeekLink(NOTICE_ID, notice.title(), notice.imageUrlOrNull(), notice.linkUrl()))
                : List.of();
    }

    @Override
    public Popups popups() {
        return new Popups(List.of());
    }

    @Override
    public Hidden hide(long popupId, long hideDays) {
        return new Hidden(popupId, LocalDate.now(clock.withZone(LEGACY_ZONE)).plusDays(Math.max(0, hideDays)).toString());
    }
}
