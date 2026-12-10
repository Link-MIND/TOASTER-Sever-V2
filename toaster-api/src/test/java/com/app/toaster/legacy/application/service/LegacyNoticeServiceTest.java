package com.app.toaster.legacy.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.WeekLink;
import com.app.toaster.legacy.application.port.out.LegacyHomeCardPort;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class LegacyNoticeServiceTest {

    private static final LegacyProperties PROPS = new LegacyProperties("",
            new LegacyProperties.Notice("토스터가 웹으로 이사했어요", null, "https://toaster.test/moved"),
            null, "https://toaster.test/legacy");

    /** 3 으로 나누어떨어지지 않게 7개: 끝을 넘어 처음으로 돌아가는 주가 생긴다 */
    private static final List<LegacyHomeCardPort.Link> LINKS = LongStream.rangeClosed(1, 7)
            .mapToObj(id -> new LegacyHomeCardPort.Link(id, "링크 " + id, id == 7 ? null : id + ".png", "https://example.com/" + id))
            .toList();

    private static final LegacyHomeCardPort CARDS = new FakeCards(
            List.of(new LegacyHomeCardPort.Site(1, "사이트 1", "IT", "s1.png", "https://example.com/s1"),
                    new LegacyHomeCardPort.Site(2, "사이트 2", null, null, "https://example.com/s2")),
            LINKS);

    private record FakeCards(List<Site> sites, List<Link> links) implements LegacyHomeCardPort {
    }

    private static LegacyNoticeService at(String instant) {
        return at(CARDS, instant);
    }

    private static LegacyNoticeService at(LegacyHomeCardPort cards, String instant) {
        return new LegacyNoticeService(cards, PROPS, Clock.fixed(Instant.parse(instant), ZoneOffset.UTC));
    }

    private static List<Long> ids(List<WeekLink> links) {
        return links.stream().map(WeekLink::linkId).toList();
    }

    @Test
    void recommendSitesComeFromTheTableWithWebImages() {
        var sites = at("2026-12-09T00:00:00Z").recommendSites();

        assertThat(sites).extracting(s -> s.siteTitle()).containsExactly("사이트 1", "사이트 2");
        assertThat(sites.get(0).siteImg()).isEqualTo("https://toaster.test/legacy/s1.png");
        assertThat(sites.get(1).siteImg()).isNull();
    }

    @Test
    void sameThreeLinksAllWeekAndNextThreeFromMondayKst() {
        // 2026-12-07 은 월요일. 한국 시간 월요일 0시 = 일요일 15:00 UTC
        List<Long> monday = ids(at("2026-12-06T15:00:00Z").weekLinks(true));
        List<Long> sunday = ids(at("2026-12-13T14:59:59Z").weekLinks(true));
        List<Long> nextMonday = ids(at("2026-12-13T15:00:00Z").weekLinks(true));

        assertThat(monday).hasSize(3).isEqualTo(sunday);
        assertThat(nextMonday).hasSize(3).doesNotContainAnyElementsOf(monday);
        assertThat(ids(at("2026-12-06T14:59:59Z").weekLinks(true))).doesNotContainAnyElementsOf(monday);   // 한국 시간으론 아직 지난주
    }

    @Test
    void everyLinkComesAroundAndWrapsPastTheEnd() {
        Set<Long> seen = new HashSet<>();
        Instant monday = Instant.parse("2026-12-06T15:00:00Z");
        for (int week = 0; week < 7; week++) {
            List<Long> links = ids(at(monday.plusSeconds(week * 7L * 86_400).toString()).weekLinks(true));
            assertThat(links).hasSize(3).doesNotHaveDuplicates();
            seen.addAll(links);
        }
        assertThat(seen).hasSize(LINKS.size());
    }

    @Test
    void webNoticeOnlyForOldAndroidApp() {
        LegacyNoticeService service = at("2026-12-09T00:00:00Z");

        assertThat(service.weekLinks(false)).hasSize(4).first().extracting(WeekLink::linkUrl).isEqualTo("https://toaster.test/moved");
        assertThat(service.weekLinks(true)).hasSize(3).noneMatch(link -> link.linkId() == 9001);
    }

    @Test
    void emptyTablesMeanNoCardsButTheNoticeStays() {
        LegacyNoticeService service = at(new FakeCards(List.of(), List.of()), "2026-12-09T00:00:00Z");

        assertThat(service.recommendSites()).isEmpty();
        assertThat(service.weekLinks(true)).isEmpty();
        assertThat(ids(service.weekLinks(false))).containsExactly(9001L);
    }

    @Test
    void fewerLinksThanAWeekShowsEachOnce() {
        LegacyNoticeService service = at(new FakeCards(List.of(), LINKS.subList(0, 2)), "2026-12-09T00:00:00Z");

        assertThat(ids(service.weekLinks(true))).containsExactlyInAnyOrder(1L, 2L);
    }
}
