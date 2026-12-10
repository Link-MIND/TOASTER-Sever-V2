package com.app.toaster.identity.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.in.SignInCommand;
import com.app.toaster.identity.application.port.in.SignInResult;
import com.app.toaster.identity.application.port.in.SignInUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.domain.Platform;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest({WebSignInController.class, WebSession.class})
class WebSignInControllerTest {

    private static final String ORIGIN = "https://toaster.test";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SignInUseCase signInUseCase;

    @Test
    void kakaoCodeSignInSetsHttpOnlyRefreshCookie() throws Exception {
        SignInCommand command = new SignInCommand(SocialProvider.KAKAO,
                new SocialCredential.AuthorizationCode("code-1", "https://toaster.test/auth/kakao/callback"),
                "browser-1", Platform.WEB, null);
        given(signInUseCase.signIn(command)).willReturn(new SignInResult(1L, new TokenPair("access", "refresh"), true));

        String cookie = mvc.perform(post("/api/v1/auth/web/sign-in").header(HttpHeaders.ORIGIN, ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"provider":"KAKAO","code":"code-1",
                                 "redirectUri":"https://toaster.test/auth/kakao/callback","deviceKey":"browser-1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(jsonPath("$.newUser").value(true))
                .andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE);

        assertThat(cookie).startsWith("toaster_rt=refresh;")
                .contains("Path=/api/v1/auth/web", "HttpOnly", "Secure", "SameSite=Lax", "Max-Age=2592000");
    }

    @Test
    void appleUsesIdToken() throws Exception {
        given(signInUseCase.signIn(any())).willReturn(new SignInResult(1L, new TokenPair("a", "r"), false));

        mvc.perform(post("/api/v1/auth/web/sign-in").header(HttpHeaders.ORIGIN, ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"APPLE\",\"idToken\":\"id-token\",\"deviceKey\":\"b\"}"))
                .andExpect(status().isOk());

        then(signInUseCase).should().signIn(new SignInCommand(SocialProvider.APPLE,
                new SocialCredential.Token("id-token"), "b", Platform.WEB, null));
    }

    @Test
    void missingCredentialIs400() throws Exception {
        mvc.perform(post("/api/v1/auth/web/sign-in").header(HttpHeaders.ORIGIN, ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"provider\":\"KAKAO\",\"deviceKey\":\"b\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void foreignOriginIs403() throws Exception {
        mvc.perform(post("/api/v1/auth/web/sign-in").header(HttpHeaders.ORIGIN, "https://evil.example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"APPLE\",\"idToken\":\"t\",\"deviceKey\":\"b\"}"))
                .andExpect(status().isForbidden());
    }
}
