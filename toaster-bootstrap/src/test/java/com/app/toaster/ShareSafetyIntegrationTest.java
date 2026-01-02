package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 공용 컬렉션으로 나쁜 링크가 퍼지는 것을 막는 장치: 게스트 제한, 시간당 올리기 제한, 신고.
 */
class ShareSafetyIntegrationTest extends IntegrationTestSupport {

    private static final String BASE = "/api/v1/shared-collections";

    @Test
    void guestCanJoinAndReadButCannotSpreadUntilLinked() throws Exception {
        String owner = access(signIn("safety-owner-1", "ios", "IOS"));
        int collection = createCollection(owner, "여행");
        addItem(owner, collection, "https://safety.com/a");
        String editorInvite = inviteToken(owner, collection, "EDITOR");

        String guest = access(perform(post("/api/v1/auth/guest"), null, "{\"deviceKey\":\"safety-guest-1\",\"platform\":\"IOS\"}"));
        perform(post("/api/v1/invites/" + editorInvite + "/accept"), guest, null);
        assertThat(itemIds(guest, collection)).hasSize(1);

        assertThat(code(expect(post(BASE + "/" + collection + "/items"), guest, "{\"url\":\"https://spam.example\"}", 403)))
                .isEqualTo("SOCIAL_ACCOUNT_REQUIRED");
        assertThat(code(expect(post(BASE), guest, "{\"title\":\"스팸\"}", 403))).isEqualTo("SOCIAL_ACCOUNT_REQUIRED");

        given(verifySocialIdentityPort.verify(eq(SocialProvider.KAKAO), eq(new SocialCredential.Token("safety-kakao-1"))))
                .willReturn(new SocialIdentity(SocialProvider.KAKAO, "safety-kakao-1", "연결함"));
        perform(post("/api/v1/auth/link"), guest, "{\"provider\":\"KAKAO\",\"socialToken\":\"safety-kakao-1\"}");

        addItem(guest, collection, "https://safety.com/b");
        assertThat(itemIds(owner, collection)).hasSize(2);
    }

    @Test
    void itemsPerHourAreLimitedPerUser() throws Exception {
        // 한 시간 칸 경계에서 세기가 초기화되지 않게 다음 정시 직후로 옮긴다
        long millisToNextHour = 3_600_000L - clock.millis() % 3_600_000L;
        clock.advance(Duration.ofMillis(millisToNextHour + 1_000));
        String owner = access(signIn("safety-owner-2", "ios", "IOS"));
        String other = access(signIn("safety-other-2", "ios", "IOS"));
        int collection = createCollection(owner, "도배");
        perform(post("/api/v1/invites/" + inviteToken(owner, collection, "EDITOR") + "/accept"), other, null);

        for (int i = 0; i < 30; i++) {
            addItem(owner, collection, "https://flood.example/" + i);
        }
        assertThat(code(expect(post(BASE + "/" + collection + "/items"), owner, "{\"url\":\"https://flood.example/x\"}", 429)))
                .isEqualTo("TOO_MANY_REQUESTS");
        addItem(other, collection, "https://flood.example/other");   // 사람마다 따로 센다

        clock.advance(Duration.ofHours(1));
        addItem(owner, collection, "https://flood.example/next-hour");
    }

    @Test
    void threeReportersHideTheItem() throws Exception {
        String owner = access(signIn("safety-owner-3", "ios", "IOS"));
        int collection = createCollection(owner, "신고");
        String viewerInvite = inviteToken(owner, collection, "VIEWER");
        String a = access(signIn("safety-a-3", "ios", "IOS"));
        String b = access(signIn("safety-b-3", "ios", "IOS"));
        String c = access(signIn("safety-c-3", "ios", "IOS"));
        String stranger = access(signIn("safety-stranger-3", "ios", "IOS"));
        for (String member : List.of(a, b, c)) {
            perform(post("/api/v1/invites/" + viewerInvite + "/accept"), member, null);
        }
        int item = addItem(owner, collection, "https://phishing.example/login");
        String reports = BASE + "/" + collection + "/items/" + item + "/reports";
        String phishing = "{\"reason\":\"PHISHING_OR_MALWARE\"}";

        assertThat(code(expect(post(reports), owner, phishing, 400))).isEqualTo("CANNOT_REPORT_OWN_ITEM");
        expect(post(reports), stranger, phishing, 404);
        assertThat(JsonPath.<Boolean>read(perform(post(reports), a, phishing), "$.hidden")).isFalse();
        assertThat(JsonPath.<Boolean>read(perform(post(reports), a, phishing), "$.hidden")).isFalse();   // 같은 사람은 한 번만
        assertThat(JsonPath.<Boolean>read(perform(post(reports), b, "{\"reason\":\"SPAM\"}"), "$.hidden")).isFalse();
        assertThat(itemIds(owner, collection)).containsExactly(item);

        assertThat(JsonPath.<Boolean>read(perform(post(reports), c, phishing), "$.hidden")).isTrue();
        assertThat(itemIds(owner, collection)).isEmpty();
        assertThat(count("SELECT count(*) FROM shared_item_reports WHERE item_id = ?", item)).isEqualTo(3);

        // 탈퇴하면 그 사람의 신고는 지운다
        long aId = JsonPath.<Integer>read(perform(get("/api/v1/users/me"), a, null), "$.userId");
        noContent(delete("/api/v1/users/me"), a, null);
        assertThat(count("SELECT count(*) FROM shared_item_reports WHERE reporter_id = ?", aId)).isZero();
    }

    private int createCollection(String token, String title) throws Exception {
        return JsonPath.read(expect(post(BASE), token, "{\"title\":\"" + title + "\"}", 201), "$.id");
    }

    private String inviteToken(String token, int collection, String role) throws Exception {
        String url = JsonPath.read(expect(post(BASE + "/" + collection + "/invites"), token,
                "{\"role\":\"" + role + "\"}", 201), "$.url");
        return url.substring(url.lastIndexOf('/') + 1);
    }

    private int addItem(String token, int collection, String url) throws Exception {
        return JsonPath.read(perform(post(BASE + "/" + collection + "/items"), token, "{\"url\":\"" + url + "\"}"), "$.id");
    }

    private List<Integer> itemIds(String token, int collection) throws Exception {
        return JsonPath.read(perform(get(BASE + "/" + collection + "/items?burnt=false"), token, null), "$.items[*].id");
    }

    private static String code(String body) {
        return JsonPath.read(body, "$.code");
    }
}
