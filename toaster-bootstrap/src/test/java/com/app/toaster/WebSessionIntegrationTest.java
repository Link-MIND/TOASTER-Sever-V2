package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * 웹: 인가 코드 로그인 → 쿠키 → 새로고침마다 재발급(회전) → 로그아웃.
 */
class WebSessionIntegrationTest extends IntegrationTestSupport {

    private static final String ORIGIN = "https://toaster.test";
    private static final String REDIRECT = "https://toaster.test/auth/kakao/callback";

    @Test
    void cookieSessionLifecycle() throws Exception {
        given(verifySocialIdentityPort.verify(eq(SocialProvider.KAKAO), eq(new SocialCredential.AuthorizationCode("code-w1", REDIRECT))))
                .willReturn(new SocialIdentity(SocialProvider.KAKAO, "web-1", "웹유저"));

        MockHttpServletResponse signIn = mvc.perform(post("/api/v1/auth/web/sign-in").header(HttpHeaders.ORIGIN, ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"provider":"KAKAO","code":"code-w1","redirectUri":"%s","deviceKey":"browser-1"}
                                """.formatted(REDIRECT)))
                .andExpect(status().isOk()).andReturn().getResponse();
        String access = JsonPath.read(signIn.getContentAsString(), "$.accessToken");
        String refresh1 = refreshCookie(signIn);

        mvc.perform(get("/api/v1/users/me").header("Authorization", "Bearer " + access)).andExpect(status().isOk());

        // 새로고침: 쿠키로 access token 재발급 + refresh 회전
        MockHttpServletResponse reissue = mvc.perform(post("/api/v1/auth/web/reissue").header(HttpHeaders.ORIGIN, ORIGIN)
                        .cookie(new Cookie("toaster_rt", refresh1)))
                .andExpect(status().isOk()).andReturn().getResponse();
        String refresh2 = refreshCookie(reissue);
        String access2 = JsonPath.read(reissue.getContentAsString(), "$.accessToken");
        assertThat(refresh2).isNotEqualTo(refresh1);

        // 이전 쿠키는 재사용 불가, 다른 사이트에서 온 요청도 불가
        mvc.perform(post("/api/v1/auth/web/reissue").header(HttpHeaders.ORIGIN, ORIGIN).cookie(new Cookie("toaster_rt", refresh1)))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/web/reissue").header(HttpHeaders.ORIGIN, "https://evil.example")
                        .cookie(new Cookie("toaster_rt", refresh2)))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/auth/web/sign-out").header(HttpHeaders.ORIGIN, ORIGIN)
                        .header("Authorization", "Bearer " + access2))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/auth/web/reissue").header(HttpHeaders.ORIGIN, ORIGIN).cookie(new Cookie("toaster_rt", refresh2)))
                .andExpect(status().isUnauthorized());
        assertThat(jdbc.sql("select count(*) from devices where platform = 'WEB' and device_key = 'browser-1'")
                .query(Long.class).single()).isZero();
    }

    private static String refreshCookie(MockHttpServletResponse response) {
        String header = response.getHeader(HttpHeaders.SET_COOKIE);
        assertThat(header).startsWith("toaster_rt=");
        return header.substring("toaster_rt=".length(), header.indexOf(';'));
    }
}
