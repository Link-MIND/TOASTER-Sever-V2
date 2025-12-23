package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 컬렉션 생성 → 링크 담기 → 필터/개수 → 정렬 → 삭제 시 소속 정리 → 동기화 피드.
 */
class CollectionFlowIntegrationTest extends IntegrationTestSupport {

    @Test
    void collectionLifecycle() throws Exception {
        String token = access(signIn("col-1", "ios", "IOS"));

        int dev = createCollection(token, "개발");
        int travel = createCollection(token, "  여행 ");
        expect(post("/api/v1/collections"), token, "{\"title\":\"개발\"}", 409);

        int a = saveLink(token, "https://a.com", List.of(dev, travel));
        int b = saveLink(token, "https://b.com", List.of(dev));
        int c = saveLink(token, "https://c.com", List.of());

        // 이미 있는 링크를 컬렉션을 지정해 다시 저장하면 소속이 더해진다
        int cAgain = saveLink(token, "https://c.com", List.of(travel));
        assertThat(cAgain).isEqualTo(c);

        assertThat(linkIds(token, "?collectionId=" + dev)).containsExactly(b, a);
        assertThat(linkIds(token, "?collectionId=" + travel)).containsExactly(c, a);
        assertThat(linkIds(token, "?unassigned=true")).isEmpty();

        noContent(put("/api/v1/links/" + c + "/collections"), token, "{\"collectionIds\":[]}");
        noContent(patch("/api/v1/links/" + a + "/read-status"), token, "{\"read\":true}");
        assertThat(linkIds(token, "?unassigned=true")).containsExactly(c);

        String counts = perform(get("/api/v1/links/counts"), token, null);
        assertThat(JsonPath.<Integer>read(counts, "$.all.total")).isEqualTo(3);
        assertThat(JsonPath.<Integer>read(counts, "$.all.unread")).isEqualTo(2);
        assertThat(JsonPath.<Integer>read(counts, "$.unassigned.total")).isEqualTo(1);
        assertThat(JsonPath.<List<Integer>>read(counts, "$.collections[?(@.collectionId == " + dev + ")].count.total"))
                .containsExactly(2);
        assertThat(JsonPath.<List<Integer>>read(counts, "$.collections[?(@.collectionId == " + dev + ")].count.unread"))
                .containsExactly(1);

        // 정렬: 수동 순서 변경, 최근 열어본 순
        noContent(put("/api/v1/collections/order"), token, "{\"collectionIds\":[%d,%d]}".formatted(travel, dev));
        assertThat(collectionIds(token, "")).containsExactly(travel, dev);
        expect(put("/api/v1/collections/order"), token, "{\"collectionIds\":[%d]}".formatted(dev), 400);
        noContent(post("/api/v1/collections/" + dev + "/open"), token, null);
        assertThat(collectionIds(token, "?sort=RECENTLY_OPENED")).containsExactly(dev, travel);

        // 컬렉션 삭제: 링크는 남고 소속만 빠지며, 동기화 피드에 실린다
        String linkCursor = JsonPath.read(perform(get("/api/v1/links/changes"), token, null), "$.nextCursor");
        String collectionCursor = JsonPath.read(perform(get("/api/v1/collections/changes"), token, null), "$.nextCursor");
        noContent(delete("/api/v1/collections/" + dev), token, null);

        assertThat(collectionIds(token, "")).containsExactly(travel);
        assertThat(linkIds(token, "?unassigned=true")).containsExactly(c, b);
        String linkChanges = perform(get("/api/v1/links/changes?since=" + linkCursor), token, null);
        assertThat(JsonPath.<List<Integer>>read(linkChanges, "$.items[*].id")).containsExactlyInAnyOrder(a, b);
        assertThat(JsonPath.<List<Integer>>read(linkChanges, "$.items[?(@.id == " + a + ")].link.collectionIds[*]"))
                .containsExactly(travel);
        String collectionChanges = perform(get("/api/v1/collections/changes?since=" + collectionCursor), token, null);
        assertThat(JsonPath.<Integer>read(collectionChanges, "$.items[0].id")).isEqualTo(dev);
        assertThat(JsonPath.<Boolean>read(collectionChanges, "$.items[0].deleted")).isTrue();

        // 지운 이름은 다시 쓸 수 있다
        createCollection(token, "개발");
    }

    @Test
    void cannotUseOtherUsersCollections() throws Exception {
        String owner = access(signIn("col-2", "ios", "IOS"));
        String stranger = access(signIn("col-3", "ios", "IOS"));
        int ownersCollection = createCollection(owner, "비밀");
        int strangersLink = saveLink(stranger, "https://s.com", List.of());

        expect(post("/api/v1/links"), stranger,
                "{\"url\":\"https://x.com\",\"collectionIds\":[" + ownersCollection + "]}", 404);
        expect(put("/api/v1/links/" + strangersLink + "/collections"), stranger,
                "{\"collectionIds\":[" + ownersCollection + "]}", 404);
        expect(patch("/api/v1/collections/" + ownersCollection + "/title"), stranger, "{\"title\":\"x\"}", 404);
        expect(delete("/api/v1/collections/" + ownersCollection), stranger, null, 404);
        // 남의 컬렉션으로 필터하면 빈 목록 (존재 여부를 드러내지 않는다)
        assertThat(linkIds(stranger, "?collectionId=" + ownersCollection)).isEmpty();
    }

    @Test
    void deletingLinkRemovesItFromCollectionCounts() throws Exception {
        String token = access(signIn("col-4", "mac", "MACOS"));
        int box = createCollection(token, "박스");
        int link = saveLink(token, "https://d.com", List.of(box));

        noContent(delete("/api/v1/links/" + link), token, null);

        String counts = perform(get("/api/v1/links/counts"), token, null);
        assertThat(JsonPath.<Integer>read(counts, "$.all.total")).isZero();
        assertThat(JsonPath.<List<Object>>read(counts, "$.collections")).isEmpty();
    }

    @Test
    void withdrawRemovesCollectionsAndMemberships() throws Exception {
        String token = access(signIn("col-5", "android", "ANDROID"));
        int box = createCollection(token, "박스");
        saveLink(token, "https://e.com", List.of(box));
        long userId = JsonPath.<Integer>read(perform(get("/api/v1/users/me"), token, null), "$.userId");

        noContent(delete("/api/v1/users/me"), token, null);

        assertThat(count("select count(*) from collections where owner_id = ?", userId)).isZero();
        assertThat(count("select count(*) from link_collections where owner_id = ?", userId)).isZero();
        assertThat(count("select count(*) from links where owner_id = ?", userId)).isZero();
    }

    private int createCollection(String token, String title) throws Exception {
        return JsonPath.read(expect(post("/api/v1/collections"), token, "{\"title\":\"" + title + "\"}", 201), "$.id");
    }

    private int saveLink(String token, String url, List<Integer> collectionIds) throws Exception {
        return JsonPath.read(perform(post("/api/v1/links"), token,
                "{\"url\":\"%s\",\"collectionIds\":%s}".formatted(url, collectionIds)), "$.id");
    }

    private List<Integer> linkIds(String token, String query) throws Exception {
        return JsonPath.read(perform(get("/api/v1/links" + query), token, null), "$.items[*].id");
    }

    private List<Integer> collectionIds(String token, String query) throws Exception {
        return JsonPath.read(perform(get("/api/v1/collections" + query), token, null), "$.items[*].id");
    }
}
