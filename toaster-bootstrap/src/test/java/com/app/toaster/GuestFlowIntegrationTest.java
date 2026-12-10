package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.in.PurgeUnreachableGuestsUseCase;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * 로그인 없이 시작 → 쓰다가 소셜 계정 연결 → 그 소셜로 로그인하면 같은 계정. 다시 들어올 수 없는 게스트는 정리된다.
 */
class GuestFlowIntegrationTest extends IntegrationTestSupport {

    private static final String ORIGIN = "https://toaster.test";
    private static final String REDIRECT = "https://toaster.test/auth/kakao/callback";

    @Autowired
    PurgeUnreachableGuestsUseCase purgeUnreachableGuestsUseCase;

    @Test
    void guestKeepsDataAfterLinkingKakao() throws Exception {
        String guest = access(perform(post("/api/v1/auth/guest"), null,
                "{\"deviceKey\":\"guest-ios-1\",\"platform\":\"IOS\"}"));
        String me = perform(get("/api/v1/users/me"), guest, null);
        assertThat(JsonPath.<String>read(me, "$.nickname")).isEqualTo("게스트");
        assertThat(JsonPath.<List<String>>read(me, "$.providers")).isEmpty();
        int guestId = JsonPath.read(me, "$.userId");
        perform(post("/api/v1/links"), guest, "{\"url\":\"https://example.com/guest-1\"}");

        given(verifySocialIdentityPort.verify(eq(SocialProvider.KAKAO), eq(new SocialCredential.Token("kakao-guest-1"))))
                .willReturn(new SocialIdentity(SocialProvider.KAKAO, "guest-kakao-1", "카카오닉"));
        String linked = perform(post("/api/v1/auth/link"), guest, "{\"provider\":\"KAKAO\",\"socialToken\":\"kakao-guest-1\"}");
        assertThat(JsonPath.<String>read(linked, "$.nickname")).isEqualTo("카카오닉");
        assertThat(JsonPath.<List<String>>read(linked, "$.providers")).containsExactly("KAKAO");
        // 같은 소셜 계정을 다시 연결해도 그대로
        perform(post("/api/v1/auth/link"), guest, "{\"provider\":\"KAKAO\",\"socialToken\":\"kakao-guest-1\"}");

        // 다른 기기에서 그 카카오로 로그인 → 같은 계정, 게스트 때 저장한 링크가 있다
        String other = perform(post("/api/v1/auth/sign-in"), null, """
                {"provider":"KAKAO","socialToken":"kakao-guest-1","deviceKey":"guest-mac-1","platform":"MACOS"}
                """);
        assertThat(JsonPath.<Boolean>read(other, "$.newUser")).isFalse();
        assertThat(JsonPath.<Integer>read(perform(get("/api/v1/users/me"), access(other), null), "$.userId")).isEqualTo(guestId);
        assertThat(perform(get("/api/v1/links"), access(other), null)).contains("https://example.com/guest-1");
    }

    @Test
    void socialAccountOfAnotherUserCannotBeLinked() throws Exception {
        signIn("guest-taken-1", "guest-taken-ios", "IOS");   // 이미 가입된 카카오
        String guest = access(perform(post("/api/v1/auth/guest"), null,
                "{\"deviceKey\":\"guest-ios-2\",\"platform\":\"IOS\"}"));

        String body = expect(post("/api/v1/auth/link"), guest,
                "{\"provider\":\"KAKAO\",\"socialToken\":\"token-guest-taken-1\"}", 409);
        assertThat(JsonPath.<String>read(body, "$.code")).isEqualTo("SOCIAL_ACCOUNT_IN_USE");

        // 같은 종류의 다른 카카오를 이미 가진 계정에 또 붙일 수는 없다
        given(verifySocialIdentityPort.verify(eq(SocialProvider.KAKAO), eq(new SocialCredential.Token("kakao-second"))))
                .willReturn(new SocialIdentity(SocialProvider.KAKAO, "guest-kakao-second", null));
        String owner = access(signIn("guest-owner-1", "guest-owner-ios", "IOS"));
        String second = expect(post("/api/v1/auth/link"), owner, "{\"provider\":\"KAKAO\",\"socialToken\":\"kakao-second\"}", 409);
        assertThat(JsonPath.<String>read(second, "$.code")).isEqualTo("PROVIDER_ALREADY_LINKED");
    }

    @Test
    void webGuestLinksWithAuthorizationCode() throws Exception {
        MockHttpServletResponse signUp = mvc.perform(post("/api/v1/auth/web/guest").header(HttpHeaders.ORIGIN, ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"deviceKey\":\"guest-browser-1\"}"))
                .andExpect(status().isOk()).andReturn().getResponse();
        String guest = JsonPath.read(signUp.getContentAsString(), "$.accessToken");
        String cookie = signUp.getHeader(HttpHeaders.SET_COOKIE);
        String refresh = cookie.substring("toaster_rt=".length(), cookie.indexOf(';'));

        // 새로고침: 쿠키로 게스트 세션 유지
        mvc.perform(post("/api/v1/auth/web/reissue").header(HttpHeaders.ORIGIN, ORIGIN).cookie(new Cookie("toaster_rt", refresh)))
                .andExpect(status().isOk());

        given(verifySocialIdentityPort.verify(eq(SocialProvider.KAKAO), eq(new SocialCredential.AuthorizationCode("code-g1", REDIRECT))))
                .willReturn(new SocialIdentity(SocialProvider.KAKAO, "guest-web-kakao-1", "웹카카오"));
        String linked = perform(post("/api/v1/auth/web/link"), guest,
                "{\"provider\":\"KAKAO\",\"code\":\"code-g1\",\"redirectUri\":\"" + REDIRECT + "\"}");
        assertThat(JsonPath.<List<String>>read(linked, "$.providers")).containsExactly("KAKAO");
    }

    @Test
    void unreachableGuestIsPurgedWithData() throws Exception {
        String lost = access(perform(post("/api/v1/auth/guest"), null, "{\"deviceKey\":\"guest-lost\",\"platform\":\"ANDROID\"}"));
        long lostId = JsonPath.<Integer>read(perform(get("/api/v1/users/me"), lost, null), "$.userId");
        perform(post("/api/v1/links"), lost, "{\"url\":\"https://example.com/guest-lost\"}");
        noContent(post("/api/v1/auth/sign-out"), lost, null);   // 열쇠(세션)를 잃은 게스트

        String kept = access(perform(post("/api/v1/auth/guest"), null, "{\"deviceKey\":\"guest-kept\",\"platform\":\"ANDROID\"}"));
        long keptId = JsonPath.<Integer>read(perform(get("/api/v1/users/me"), kept, null), "$.userId");

        purgeUnreachableGuestsUseCase.purgeUnreachableGuests();
        assertThat(count("select count(*) from users where id = ?", lostId)).isEqualTo(1);   // 하루가 지나기 전에는 남긴다

        clock.advance(Duration.ofDays(2));
        purgeUnreachableGuestsUseCase.purgeUnreachableGuests();

        assertThat(count("select count(*) from users where id = ?", lostId)).isZero();
        assertThat(count("select count(*) from links where owner_id = ?", lostId)).isZero();
        assertThat(count("select count(*) from users where id = ?", keptId)).isEqualTo(1);   // 세션이 살아 있는 게스트는 그대로
    }
}
