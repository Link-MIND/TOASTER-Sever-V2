package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.out.VerifySocialIdentityPort;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.link.application.port.in.RefreshLinkPreviewUseCase;
import com.app.toaster.link.application.port.out.FetchLinkPreviewPort;
import com.app.toaster.link.application.port.out.FetchLinkPreviewPort.FetchedPreview;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * 링크/인증 흐름. 공통 설정과 헬퍼는 {@link IntegrationTestSupport}.
 */
class ToasterFlowIntegrationTest extends IntegrationTestSupport {

    @Test
    void requiresAuthentication() throws Exception {
        mvc.perform(get("/api/v1/links")).andExpect(status().isUnauthorized());
    }

    @Test
    void signInRegistersOnceAndSharesAccountAcrossDevices() throws Exception {
        String ios = signIn("kakao-1", "ios-device", "IOS");
        String mac = signIn("kakao-1", "mac-device", "MACOS");

        assertThat(JsonPath.<Boolean>read(ios, "$.newUser")).isTrue();
        assertThat(JsonPath.<Boolean>read(mac, "$.newUser")).isFalse();

        String saved = perform(post("/api/v1/links"), access(ios), "{\"url\":\"https://example.com/a\"}");
        mvc.perform(get("/api/v1/links").header("Authorization", "Bearer " + access(mac)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value(JsonPath.<Integer>read(saved, "$.id")))
                .andExpect(jsonPath("$.items[0].title").value("example.com"));
    }

    @Test
    void linkLifecycleIsVisibleThroughSyncFeed() throws Exception {
        String token = access(signIn("kakao-2", "ios", "IOS"));

        int id = JsonPath.read(perform(post("/api/v1/links"), token, "{\"url\":\"https://example.com/b\"}"), "$.id");
        int sameId = JsonPath.read(perform(post("/api/v1/links"), token, "{\"url\":\" https://example.com/b \"}"), "$.id");
        assertThat(sameId).isEqualTo(id);

        String initial = perform(get("/api/v1/links/changes"), token, null);
        assertThat(JsonPath.<Integer>read(initial, "$.items.length()")).isEqualTo(1);
        assertThat(JsonPath.<Boolean>read(initial, "$.hasMore")).isFalse();
        String cursor = JsonPath.read(initial, "$.nextCursor");

        noContent(patch("/api/v1/links/" + id + "/title"), token, "{\"title\":\"나중에 읽기\"}");
        noContent(patch("/api/v1/links/" + id + "/read-status"), token, "{\"read\":true}");
        mvc.perform(get("/api/v1/links/" + id).header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.title").value("나중에 읽기"))
                .andExpect(jsonPath("$.read").value(true));
        mvc.perform(get("/api/v1/links?read=false").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.items.length()").value(0));

        String afterEdit = perform(get("/api/v1/links/changes?since=" + cursor), token, null);
        assertThat(JsonPath.<Integer>read(afterEdit, "$.items.length()")).isEqualTo(1);
        cursor = JsonPath.read(afterEdit, "$.nextCursor");

        mvc.perform(delete("/api/v1/links/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        String afterDelete = perform(get("/api/v1/links/changes?since=" + cursor), token, null);
        assertThat(JsonPath.<Integer>read(afterDelete, "$.items[0].id")).isEqualTo(id);
        assertThat(JsonPath.<Boolean>read(afterDelete, "$.items[0].deleted")).isTrue();

        int resavedId = JsonPath.read(perform(post("/api/v1/links"), token, "{\"url\":\"https://example.com/b\"}"), "$.id");
        assertThat(resavedId).isNotEqualTo(id);
    }

    @Test
    void cannotSeeOtherUsersLinks() throws Exception {
        String owner = access(signIn("kakao-3", "ios", "IOS"));
        String stranger = access(signIn("kakao-4", "ios", "IOS"));
        int id = JsonPath.read(perform(post("/api/v1/links"), owner, "{\"url\":\"https://example.com/c\"}"), "$.id");

        mvc.perform(get("/api/v1/links/" + id).header("Authorization", "Bearer " + stranger))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LINK_NOT_FOUND"));
        mvc.perform(delete("/api/v1/links/" + id).header("Authorization", "Bearer " + stranger))
                .andExpect(status().isNotFound());
    }

    @Test
    void previewIsSharedAndUsedAsFallbackTitle() throws Exception {
        given(fetchLinkPreviewPort.fetch(any())).willReturn(Optional.of(
                new FetchedPreview("OG 제목", "설명", "https://example.com/og.png", "Example", false)));
        String token = access(signIn("kakao-5", "mac", "MACOS"));
        int id = JsonPath.read(perform(post("/api/v1/links"), token, "{\"url\":\"https://example.com/d\"}"), "$.id");

        refreshLinkPreviewUseCase.refresh("https://example.com/d");

        mvc.perform(get("/api/v1/links/" + id).header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.title").value("OG 제목"))
                .andExpect(jsonPath("$.preview.imageUrl").value("https://example.com/og.png"))
                .andExpect(jsonPath("$.preview.frameable").value(false));
    }

    @Test
    void refreshTokenRotatesAndSignOutRevokesOnlyThatDevice() throws Exception {
        String ios = signIn("apple-1", "ios", "IOS", SocialProvider.APPLE);
        String mac = signIn("apple-1", "mac", "MACOS", SocialProvider.APPLE);
        String iosRefresh = JsonPath.read(ios, "$.refreshToken");

        String reissued = perform(post("/api/v1/auth/reissue"), null, "{\"refreshToken\":\"" + iosRefresh + "\"}");
        assertThat(JsonPath.<String>read(reissued, "$.refreshToken")).isNotEqualTo(iosRefresh);
        mvc.perform(json(post("/api/v1/auth/reissue"), "{\"refreshToken\":\"" + iosRefresh + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"));

        mvc.perform(post("/api/v1/auth/sign-out").header("Authorization", "Bearer " + access(mac)))
                .andExpect(status().isNoContent());
        mvc.perform(json(post("/api/v1/auth/reissue"), "{\"refreshToken\":\"" + JsonPath.read(mac, "$.refreshToken") + "\"}"))
                .andExpect(status().isUnauthorized());
        perform(post("/api/v1/auth/reissue"), null, "{\"refreshToken\":\"" + JsonPath.read(reissued, "$.refreshToken") + "\"}");
    }

    @Test
    void unknownPathIs404AndWrongMethodIs405NotServerError() throws Exception {
        String token = access(signIn("kakao-unknown-path", "ios-unknown-path", "IOS"));

        String notFound = expect(get("/no/such/path"), token, null, 404);
        String wrongMethod = expect(delete("/api/v1/users/me/push-nope"), token, null, 404);
        String methodNotAllowed = expect(put("/api/v1/links"), token, "{}", 405);

        assertThat(JsonPath.<String>read(notFound, "$.code")).isEqualTo("NOT_FOUND");
        assertThat(JsonPath.<String>read(wrongMethod, "$.code")).isEqualTo("NOT_FOUND");
        assertThat(JsonPath.<String>read(methodNotAllowed, "$.code")).isEqualTo("METHOD_NOT_ALLOWED");
    }

    @Test
    void withdrawRemovesIdentityAndLinks() throws Exception {
        String token = access(signIn("kakao-6", "android", "ANDROID"));
        perform(post("/api/v1/links"), token, "{\"url\":\"https://example.com/e\"}");
        long userId = JsonPath.<Integer>read(perform(get("/api/v1/users/me"), token, null), "$.userId");

        mvc.perform(delete("/api/v1/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        assertThat(count("select count(*) from links where owner_id = ?", userId)).isZero();
        assertThat(count("select count(*) from users where id = ?", userId)).isZero();
        assertThat(count("select count(*) from devices where user_id = ?", userId)).isZero();
        // 커밋된 뒤 비동기로 카카오 연결을 끊는다
        verify(disconnectSocialAccountPort, timeout(5_000)).disconnect(SocialProvider.KAKAO, "kakao-6");
    }
}
