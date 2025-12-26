package com.app.toaster.identity.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.in.SignUpGuestUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.domain.Platform;
import com.app.toaster.support.ControllerTest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest({WebGuestSignUpController.class, WebSession.class, GuestSignUpLimiter.class})
class WebGuestSignUpControllerTest {

    private static final String ORIGIN = "https://toaster.test";

    @TestConfiguration
    static class FixedClock {
        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse("2026-12-09T00:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SignUpGuestUseCase signUpGuestUseCase;

    @Test
    void guestGetsRefreshCookieLikeSignIn() throws Exception {
        given(signUpGuestUseCase.signUpGuest("browser-1", Platform.WEB, null)).willReturn(new TokenPair("access", "refresh"));

        String cookie = mvc.perform(post("/api/v1/auth/web/guest").header(HttpHeaders.ORIGIN, ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"deviceKey\":\"browser-1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE);

        assertThat(cookie).startsWith("toaster_rt=refresh;").contains("HttpOnly", "Path=/api/v1/auth/web");
    }

    @Test
    void foreignOriginIs403() throws Exception {
        mvc.perform(post("/api/v1/auth/web/guest").header(HttpHeaders.ORIGIN, "https://evil.example")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"deviceKey\":\"b\"}"))
                .andExpect(status().isForbidden());
    }
}
