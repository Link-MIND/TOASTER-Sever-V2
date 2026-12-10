package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.app.toaster.link.application.port.out.FetchLinkPreviewPort.FetchedPreview;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * 홈 화면 기능: 링크·컬렉션 검색, 이번 주 열람 현황, 그리고 쿼리를 바꾼 컬렉션별 목록의 읽음 필터.
 */
class SearchAndWeeklyStatsIntegrationTest extends IntegrationTestSupport {

    @Test
    void searchesByVisibleTitleAndUrl() throws Exception {
        given(fetchLinkPreviewPort.fetch(any())).willReturn(Optional.of(
                new FetchedPreview("Postgres 인덱스 튜닝", null, null, null, true)));
        String token = access(signIn("search-1", "ios", "IOS"));
        int byPreview = saveLink(token, "https://blog.example.com/pg", null);
        refreshLinkPreviewUseCase.refresh("https://blog.example.com/pg");
        int byOwnTitle = saveLink(token, "https://a.com/1", "스프링 INDEX 정리");
        int percent = saveLink(token, "https://a.com/2", "진도 100% 완료");
        saveLink(token, "https://a.com/3", "진도 1000 완료");

        assertThat(searchIds(token, "인덱스")).containsExactly(byPreview);
        assertThat(searchIds(token, "index")).containsExactly(byOwnTitle);           // 대소문자 무시
        assertThat(searchIds(token, "blog.example")).containsExactly(byPreview);     // URL
        assertThat(searchIds(token, "100%")).containsExactly(percent);               // % 는 글자 그대로
        assertThat(searchIds(token, "  진도  ")).hasSize(2);                          // 앞뒤 공백 무시

        // 직접 지은 제목이 있으면 미리보기 제목으로는 찾지 않는다 (화면에 보이는 제목 기준)
        noContent(patch("/api/v1/links/" + byPreview + "/title"), token, "{\"title\":\"내가 지은 이름\"}");
        assertThat(searchIds(token, "인덱스")).isEmpty();

        expect(get("/api/v1/links/search").param("q", " "), token, null, 400);
    }

    @Test
    void searchPagesWithCursorAndHidesOthersLinks() throws Exception {
        String token = access(signIn("search-2", "ios", "IOS"));
        String stranger = access(signIn("search-3", "ios", "IOS"));
        int first = saveLink(token, "https://toast.com/1", null);
        int second = saveLink(token, "https://toast.com/2", null);
        int third = saveLink(token, "https://toast.com/3", null);
        saveLink(stranger, "https://toast.com/4", null);

        String page = perform(get("/api/v1/links/search?q=toast&size=2"), token, null);
        assertThat(JsonPath.<List<Integer>>read(page, "$.items[*].id")).containsExactly(third, second);
        int cursor = JsonPath.read(page, "$.nextCursor");
        String next = perform(get("/api/v1/links/search?q=toast&size=2&cursor=" + cursor), token, null);
        assertThat(JsonPath.<List<Integer>>read(next, "$.items[*].id")).containsExactly(first);
        assertThat(JsonPath.<Object>read(next, "$.nextCursor")).isNull();
    }

    @Test
    void searchesCollectionsByTitle() throws Exception {
        String token = access(signIn("search-4", "mac", "MACOS"));
        int dev = createCollection(token, "Dev 읽을거리");
        createCollection(token, "여행");
        int devTools = createCollection(token, "dev 도구");

        String result = perform(get("/api/v1/collections/search?q=DEV"), token, null);
        assertThat(JsonPath.<List<Integer>>read(result, "$.items[*].id")).containsExactly(dev, devTools);
        expect(get("/api/v1/collections/search?q="), token, null, 400);
    }

    @Test
    void weeklyStatsCountThisWeeksSavesAndReads() throws Exception {
        String token = access(signIn("weekly-1", "ios", "IOS"));
        int a = saveLink(token, "https://w.com/1", null);
        saveLink(token, "https://w.com/2", null);
        noContent(patch("/api/v1/links/" + a + "/read-status"), token, "{\"read\":true}");

        String stats = perform(get("/api/v1/links/weekly-stats?timezone=Asia/Seoul"), token, null);
        assertThat(JsonPath.<Integer>read(stats, "$.saved")).isEqualTo(2);
        assertThat(JsonPath.<Integer>read(stats, "$.read")).isEqualTo(1);
        assertThat(Instant.parse(JsonPath.read(stats, "$.weekStart"))).isBeforeOrEqualTo(clock.instant());

        // 다음 주가 되면 0부터
        clock.advance(Duration.ofDays(8));
        String nextWeek = perform(get("/api/v1/links/weekly-stats"), token, null);
        assertThat(JsonPath.<Integer>read(nextWeek, "$.saved")).isZero();
        assertThat(JsonPath.<Integer>read(nextWeek, "$.read")).isZero();

        expect(get("/api/v1/links/weekly-stats?timezone=Mars/Base"), token, null, 400);
    }

    @Test
    void collectionPageFiltersByReadStatus() throws Exception {
        String token = access(signIn("col-page-1", "ios", "IOS"));
        int box = createCollection(token, "박스");
        int read = saveLink(token, "https://p.com/1", null, box);
        int unread = saveLink(token, "https://p.com/2", null, box);
        saveLink(token, "https://p.com/3", null);
        noContent(patch("/api/v1/links/" + read + "/read-status"), token, "{\"read\":true}");

        assertThat(linkIds(token, "?collectionId=" + box)).containsExactly(unread, read);
        assertThat(linkIds(token, "?collectionId=" + box + "&read=false")).containsExactly(unread);
        assertThat(linkIds(token, "?collectionId=" + box + "&read=true")).containsExactly(read);
        assertThat(linkIds(token, "?collectionId=" + box + "&size=1&cursor=" + unread)).containsExactly(read);
    }

    private int saveLink(String token, String url, String title, int... collectionIds) throws Exception {
        String ids = String.join(",", java.util.Arrays.stream(collectionIds).mapToObj(String::valueOf).toList());
        String body = title == null
                ? "{\"url\":\"%s\",\"collectionIds\":[%s]}".formatted(url, ids)
                : "{\"url\":\"%s\",\"title\":\"%s\",\"collectionIds\":[%s]}".formatted(url, title, ids);
        return JsonPath.read(perform(post("/api/v1/links"), token, body), "$.id");
    }

    private int createCollection(String token, String title) throws Exception {
        return JsonPath.read(expect(post("/api/v1/collections"), token, "{\"title\":\"" + title + "\"}", 201), "$.id");
    }

    private List<Integer> searchIds(String token, String q) throws Exception {
        return JsonPath.read(perform(get("/api/v1/links/search").param("q", q), token, null), "$.items[*].id");
    }

    private List<Integer> linkIds(String token, String query) throws Exception {
        return JsonPath.read(perform(get("/api/v1/links" + query), token, null), "$.items[*].id");
    }
}
