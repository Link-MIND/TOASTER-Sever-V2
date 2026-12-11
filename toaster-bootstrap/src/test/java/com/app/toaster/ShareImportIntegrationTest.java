package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 내 컬렉션의 링크를 공용 컬렉션에 넣기 (복사: 개인 링크는 그대로).
 */
class ShareImportIntegrationTest extends IntegrationTestSupport {

    private static final String BASE = "/api/v1/shared-collections";

    @Test
    void copiesMyLinksIntoSharedCollection() throws Exception {
        String me = access(signIn("import-me-1", "ios", "IOS"));
        String stranger = access(signIn("import-stranger-1", "ios", "IOS"));
        int mine = JsonPath.read(expect(post("/api/v1/collections"), me, "{\"title\":\"여행\"}", 201), "$.id");
        int a = saveLink(me, "https://import.example/a", null, mine);
        int b = saveLink(me, "https://import.example/b", "내가 정한 제목", mine);
        int sameUrlAsA = saveLink(stranger, "https://import.example/a", null, null);   // 남의 링크
        int shared = createShared(me, "같이 여행");

        String result = perform(post(BASE + "/" + shared + "/items/import"), me,
                "{\"linkIds\":[%d,%d,%d,999999]}".formatted(a, b, sameUrlAsA));

        assertThat(JsonPath.<Integer>read(result, "$.added")).isEqualTo(2);
        assertThat(JsonPath.<Integer>read(result, "$.skipped")).isEqualTo(2);
        String items = perform(get(BASE + "/" + shared + "/items"), me, null);
        assertThat(JsonPath.<List<String>>read(items, "$.items[*].url"))
                .containsExactlyInAnyOrder("https://import.example/a", "https://import.example/b");
        assertThat(JsonPath.<List<String>>read(items, "$.items[?(@.url == 'https://import.example/b')].title"))
                .containsExactly("내가 정한 제목");
        // 개인 링크·컬렉션은 그대로
        assertThat(JsonPath.<List<Integer>>read(perform(get("/api/v1/links?collectionId=" + mine), me, null), "$.items[*].id"))
                .containsExactlyInAnyOrder(a, b);

        // 다시 넣으면 그대로, 탄 뒤에 넣으면 다시 굽는다
        String again = perform(post(BASE + "/" + shared + "/items/import"), me, "{\"linkIds\":[%d,%d]}".formatted(a, b));
        assertThat(JsonPath.<Integer>read(again, "$.unchanged")).isEqualTo(2);
        clock.advance(Duration.ofDays(8));
        String rekindled = perform(post(BASE + "/" + shared + "/items/import"), me, "{\"linkIds\":[%d]}".formatted(a));
        assertThat(JsonPath.<Integer>read(rekindled, "$.rekindled")).isEqualTo(1);
    }

    @Test
    void hourlyLimitIsAllOrNothing() throws Exception {
        long millisToNextHour = 3_600_000L - clock.millis() % 3_600_000L;
        clock.advance(Duration.ofMillis(millisToNextHour + 1_000));
        String me = access(signIn("import-me-2", "ios", "IOS"));
        List<Integer> links = new ArrayList<>();
        for (int i = 0; i < 31; i++) {
            links.add(saveLink(me, "https://bulk.example/" + i, null, null));
        }
        int shared = createShared(me, "많이");

        perform(post(BASE + "/" + shared + "/items/import"), me, "{\"linkIds\":%s}".formatted(links.subList(0, 25)));
        String tooMany = expect(post(BASE + "/" + shared + "/items/import"), me,
                "{\"linkIds\":%s}".formatted(links.subList(25, 31)), 429);

        assertThat(JsonPath.<String>read(tooMany, "$.code")).isEqualTo("IMPORT_LIMIT_EXCEEDED");
        assertThat(JsonPath.<Integer>read(tooMany, "$.remaining")).isEqualTo(5);
        assertThat(count("select count(*) from shared_items where collection_id = ? and deleted_at is null", shared)).isEqualTo(25);

        perform(post(BASE + "/" + shared + "/items/import"), me, "{\"linkIds\":%s}".formatted(links.subList(25, 30)));
        assertThat(count("select count(*) from shared_items where collection_id = ? and deleted_at is null", shared)).isEqualTo(30);
        // 한 번에 30개 넘게는 못 보낸다
        expect(post(BASE + "/" + shared + "/items/import"), me, "{\"linkIds\":%s}".formatted(links), 400);
    }

    @Test
    void viewerCannotImport() throws Exception {
        String owner = access(signIn("import-owner-3", "ios", "IOS"));
        String viewer = access(signIn("import-viewer-3", "ios", "IOS"));
        int shared = createShared(owner, "보기만");
        String url = JsonPath.read(expect(post(BASE + "/" + shared + "/invites"), owner, "{\"role\":\"VIEWER\"}", 201), "$.url");
        perform(post("/api/v1/invites/" + url.substring(url.lastIndexOf('/') + 1) + "/accept"), viewer, null);
        int link = saveLink(viewer, "https://viewer.example/a", null, null);

        expect(post(BASE + "/" + shared + "/items/import"), viewer, "{\"linkIds\":[%d]}".formatted(link), 403);
    }

    private int createShared(String token, String title) throws Exception {
        return JsonPath.read(expect(post(BASE), token, "{\"title\":\"" + title + "\"}", 201), "$.id");
    }

    private int saveLink(String token, String url, String title, Integer collectionId) throws Exception {
        String body = "{\"url\":\"%s\"%s%s}".formatted(url,
                title == null ? "" : ",\"title\":\"" + title + "\"",
                collectionId == null ? "" : ",\"collectionIds\":[" + collectionId + "]");
        return JsonPath.read(perform(post("/api/v1/links"), token, body), "$.id");
    }
}
