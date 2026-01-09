package com.app.toaster.legacy.application.service;

import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase;
import com.app.toaster.legacy.application.port.out.LegacyHomeCardPort;
import com.app.toaster.legacy.application.service.LegacyProperties.Notice;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class LegacyNoticeService implements LegacyNoticeUseCase {

    private static final ZoneId LEGACY_ZONE = ZoneId.of("Asia/Seoul");
    /** 레거시 추천 사이트·링크 id 와 겹치지 않게 */
    private static final long NOTICE_ID = 9001;
    static final int WEEK_LINKS = 3;
    /** 1970-01-05 = 월요일 (epoch day 4) */
    private static final long FIRST_MONDAY = 4;

    private final LegacyHomeCardPort homeCardPort;
    private final Notice notice;
    private final String imageBaseUrl;
    private final Clock clock;

    LegacyNoticeService(LegacyHomeCardPort homeCardPort, LegacyProperties properties, Clock clock) {
        this.homeCardPort = homeCardPort;
        this.notice = properties.notice();
        this.imageBaseUrl = properties.homeImageBaseUrl();
        this.clock = clock;
    }

    @Override
    public List<RecommendSite> recommendSites() {
        return homeCardPort.sites().stream()
                .map(site -> new RecommendSite(site.id(), site.title(), site.sub(), image(site.image()), site.url()))
                .toList();
    }

    @Override
    public List<WeekLink> weekLinks(boolean iosApp) {
        List<WeekLink> cards = new ArrayList<>();
        if (!iosApp && notice.enabled()) {
            cards.add(new WeekLink(NOTICE_ID, notice.title(), notice.imageUrlOrNull(), notice.linkUrl()));
        }
        List<LegacyHomeCardPort.Link> links = homeCardPort.links();
        if (links.isEmpty()) {
            return cards;
        }
        long week = Math.floorDiv(LocalDate.now(clock.withZone(LEGACY_ZONE)).toEpochDay() - FIRST_MONDAY, 7);
        int start = (int) Math.floorMod(week * WEEK_LINKS, (long) links.size());
        for (int i = 0; i < Math.min(WEEK_LINKS, links.size()); i++) {
            LegacyHomeCardPort.Link link = links.get((start + i) % links.size());
            cards.add(new WeekLink(link.id(), link.title(), image(link.image()), link.url()));
        }
        return cards;
    }

    @Override
    public Popups popups() {
        return new Popups(List.of());
    }

    @Override
    public Hidden hide(long popupId, long hideDays) {
        return new Hidden(popupId, LocalDate.now(clock.withZone(LEGACY_ZONE)).plusDays(Math.max(0, hideDays)).toString());
    }

    private String image(String file) {
        return imageBaseUrl.isEmpty() || file == null || file.isBlank() ? null : imageBaseUrl + file;
    }
}
