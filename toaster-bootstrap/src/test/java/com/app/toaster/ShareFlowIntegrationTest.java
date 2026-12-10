package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 공용 컬렉션: 초대(카톡=EDITOR, X=VIEWER) → 참여 → 토스트 올리기 → 7일 뒤 타기/지키기/되살리기 → 위임.
 */
class ShareFlowIntegrationTest extends IntegrationTestSupport {

    private static final String BASE = "/api/v1/shared-collections";

    @Test
    void inviteJoinAndBurnLifecycle() throws Exception {
        String owner = access(signIn("share-owner", "ios", "IOS"));
        String editor = access(signIn("share-editor", "android", "ANDROID"));
        String viewer = access(signIn("share-viewer", "mac", "MACOS"));
        String stranger = access(signIn("share-stranger", "ios", "IOS"));

        int collection = JsonPath.read(expect(post(BASE), owner, "{\"title\":\"여행\"}", 201), "$.id");
        String editorToken = inviteToken(owner, collection, "EDITOR");
        String viewerToken = inviteToken(owner, collection, "VIEWER");

        // 로그인 없이 초대 미리보기
        String preview = expect(get("/api/v1/invites/" + editorToken), null, null, 200);
        assertThat(JsonPath.<String>read(preview, "$.collectionTitle")).isEqualTo("여행");
        assertThat(JsonPath.<String>read(preview, "$.ownerNickname")).isEqualTo("닉네임");
        assertThat(JsonPath.<String>read(preview, "$.role")).isEqualTo("EDITOR");

        assertThat(JsonPath.<String>read(perform(post("/api/v1/invites/" + editorToken + "/accept"), editor, null), "$.role"))
                .isEqualTo("EDITOR");
        assertThat(JsonPath.<String>read(perform(post("/api/v1/invites/" + viewerToken + "/accept"), viewer, null), "$.role"))
                .isEqualTo("VIEWER");
        perform(post("/api/v1/invites/" + viewerToken + "/accept"), editor, null);   // 이미 EDITOR → 내려가지 않음
        assertThat(myRole(editor, collection)).isEqualTo("EDITOR");

        // 권한
        expect(post(BASE + "/" + collection + "/items"), viewer, "{\"url\":\"https://trip.com/x\"}", 403);
        expect(get(BASE + "/" + collection + "/items"), stranger, null, 404);

        int byEditor = addItem(editor, collection, "https://trip.com/a");
        int byOwner = addItem(owner, collection, "https://trip.com/b");
        int byOwner2 = addItem(owner, collection, "https://trip.com/c");
        assertThat(addItem(editor, collection, " https://trip.com/a ")).isEqualTo(byEditor);  // 같은 URL 은 하나

        // 읽기: 남이 읽으면 지켜지고, 올린 사람 본인이 읽는 건 소용없다
        noContent(post(BASE + "/" + collection + "/items/" + byOwner + "/read"), viewer, null);
        noContent(post(BASE + "/" + collection + "/items/" + byEditor + "/read"), editor, null);
        String items = perform(get(BASE + "/" + collection + "/items"), owner, null);
        assertThat(JsonPath.<List<Integer>>read(items, "$.items[*].id")).containsExactly(byOwner2, byOwner, byEditor);
        assertThat(JsonPath.<List<Boolean>>read(items, "$.items[?(@.id == " + byOwner + ")].saved")).containsExactly(true);

        // 7일하고 조금 지나면: 아무도 안 읽은 토스트만 탄다
        clock.advance(Duration.ofDays(7).plusMinutes(1));
        assertThat(itemIds(owner, collection, false)).containsExactly(byOwner);
        assertThat(itemIds(owner, collection, true)).containsExactly(byOwner2, byEditor);

        // 탄 토스트 되살리기: 누가 읽거나, 다시 올리거나
        noContent(post(BASE + "/" + collection + "/items/" + byOwner2 + "/read"), editor, null);
        addItem(editor, collection, "https://trip.com/a");
        assertThat(itemIds(owner, collection, false)).containsExactly(byOwner2, byOwner, byEditor);
        assertThat(itemIds(owner, collection, true)).isEmpty();

        // 삭제 권한: 남의 것은 방장만
        expect(delete(BASE + "/" + collection + "/items/" + byOwner), editor, null, 403);
        noContent(delete(BASE + "/" + collection + "/items/" + byEditor), owner, null);

        // 초대 재발급하면 이전 링크는 무효
        String newEditorToken = inviteToken(owner, collection, "EDITOR");
        expect(get("/api/v1/invites/" + editorToken), null, null, 404);
        expect(get("/api/v1/invites/" + newEditorToken), null, null, 200);
        String detailForEditor = perform(get(BASE + "/" + collection), editor, null);
        assertThat(JsonPath.<List<Object>>read(detailForEditor, "$.invites")).isEmpty();
        // 처음 만든 VIEWER 링크는 7일이 지나 만료 → 방장 화면에서도 빠진다
        assertThat(JsonPath.<List<String>>read(perform(get(BASE + "/" + collection), owner, null), "$.invites[*].role"))
                .containsExactly("EDITOR");

        // 방장 탈퇴 → 가장 먼저 참여한 editor 가 방장, owner 가 올린 토스트는 작성자 표시만 사라짐
        long editorId = userId(editor);
        noContent(delete("/api/v1/users/me"), owner, null);
        String detail = perform(get(BASE + "/" + collection), editor, null);
        assertThat(JsonPath.<Integer>read(detail, "$.ownerId").longValue()).isEqualTo(editorId);
        assertThat(JsonPath.<String>read(detail, "$.myRole")).isEqualTo("OWNER");
        assertThat(JsonPath.<List<Object>>read(detail, "$.members")).hasSize(2);
        String afterWithdraw = perform(get(BASE + "/" + collection + "/items"), editor, null);
        assertThat(JsonPath.<List<Object>>read(afterWithdraw, "$.items[?(@.id == " + byOwner + ")].addedBy"))
                .containsExactly((Object) null);

        // 남은 사람이 다 나가면 컬렉션이 사라진다
        noContent(delete(BASE + "/" + collection + "/members/me"), viewer, null);
        noContent(delete(BASE + "/" + collection + "/members/me"), editor, null);
        expect(get(BASE + "/" + collection), editor, null, 404);
        expect(get("/api/v1/invites/" + newEditorToken), null, null, 404);
    }

    @Test
    void inviteLinkExpiresAfterSevenDays() throws Exception {
        String owner = access(signIn("expiry-owner", "ios", "IOS"));
        String late = access(signIn("expiry-late", "android", "ANDROID"));
        int collection = JsonPath.read(expect(post(BASE), owner, "{\"title\":\"만료\"}", 201), "$.id");
        String created = expect(post(BASE + "/" + collection + "/invites"), owner, "{\"role\":\"EDITOR\"}", 201);
        String url = JsonPath.read(created, "$.url");
        String token = url.substring(url.lastIndexOf('/') + 1);
        assertThat(Instant.parse(JsonPath.<String>read(created, "$.expiresAt")))
                .isEqualTo(Instant.parse(JsonPath.<String>read(created, "$.createdAt")).plus(Duration.ofDays(7)));

        clock.advance(Duration.ofDays(7).minusMinutes(1));
        expect(get("/api/v1/invites/" + token), null, null, 200);

        clock.advance(Duration.ofMinutes(1));   // 딱 7일: 만료
        expect(get("/api/v1/invites/" + token), null, null, 404);
        expect(post("/api/v1/invites/" + token + "/accept"), late, null, 404);
        assertThat(JsonPath.<List<Object>>read(perform(get(BASE + "/" + collection), owner, null), "$.invites")).isEmpty();
        expect(get(BASE + "/" + collection), late, null, 404);   // 참여되지 않았다

        // 방장이 새로 만들면 다시 참여할 수 있다
        perform(post("/api/v1/invites/" + inviteToken(owner, collection, "EDITOR") + "/accept"), late, null);
        assertThat(myRole(late, collection)).isEqualTo("EDITOR");
    }

    @Test
    void ownerCanKickButNotSelf() throws Exception {
        String owner = access(signIn("share-kick-owner", "ios", "IOS"));
        String member = access(signIn("share-kick-member", "ios", "IOS"));
        int collection = JsonPath.read(expect(post(BASE), owner, "{\"title\":\"스터디\"}", 201), "$.id");
        perform(post("/api/v1/invites/" + inviteToken(owner, collection, "EDITOR") + "/accept"), member, null);

        expect(delete(BASE + "/" + collection + "/members/" + userId(owner)), owner, null, 400);
        expect(delete(BASE + "/" + collection + "/members/" + userId(owner)), member, null, 403);
        noContent(delete(BASE + "/" + collection + "/members/" + userId(member)), owner, null);
        expect(get(BASE + "/" + collection), member, null, 404);
        assertThat(JsonPath.<List<Object>>read(perform(get(BASE), member, null), "$.items")).isEmpty();
    }

    @Test
    void itemChangesFeedCarriesTombstones() throws Exception {
        String owner = access(signIn("share-sync-owner", "mac", "MACOS"));
        int collection = JsonPath.read(expect(post(BASE), owner, "{\"title\":\"동기화\"}", 201), "$.id");
        int item = addItem(owner, collection, "https://sync.com");
        String cursor = JsonPath.read(perform(get(BASE + "/" + collection + "/items/changes"), owner, null), "$.nextCursor");

        noContent(delete(BASE + "/" + collection + "/items/" + item), owner, null);

        String changes = perform(get(BASE + "/" + collection + "/items/changes?since=" + cursor), owner, null);
        assertThat(JsonPath.<Integer>read(changes, "$.items[0].id")).isEqualTo(item);
        assertThat(JsonPath.<Boolean>read(changes, "$.items[0].deleted")).isTrue();
    }

    private String inviteToken(String token, int collection, String role) throws Exception {
        String url = JsonPath.read(expect(post(BASE + "/" + collection + "/invites"), token,
                "{\"role\":\"" + role + "\"}", 201), "$.url");
        assertThat(url).startsWith("https://toaster.test/i/");
        return url.substring(url.lastIndexOf('/') + 1);
    }

    private int addItem(String token, int collection, String url) throws Exception {
        return JsonPath.read(perform(post(BASE + "/" + collection + "/items"), token, "{\"url\":\"" + url + "\"}"), "$.id");
    }

    private List<Integer> itemIds(String token, int collection, boolean burnt) throws Exception {
        return JsonPath.read(perform(get(BASE + "/" + collection + "/items?burnt=" + burnt), token, null), "$.items[*].id");
    }

    private String myRole(String token, int collection) throws Exception {
        return JsonPath.read(perform(get(BASE + "/" + collection), token, null), "$.myRole");
    }

    private long userId(String token) throws Exception {
        return JsonPath.<Integer>read(perform(get("/api/v1/users/me"), token, null), "$.userId");
    }
}
