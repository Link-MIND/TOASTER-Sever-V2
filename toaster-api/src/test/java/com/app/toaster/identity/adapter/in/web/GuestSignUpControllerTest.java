package com.app.toaster.identity.adapter.in.web;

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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest({GuestSignUpController.class, GuestSignUpLimiter.class})
class GuestSignUpControllerTest {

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
    void createsGuestWithoutAuthentication() throws Exception {
        given(signUpGuestUseCase.signUpGuest("ios-1", Platform.IOS, "push-1")).willReturn(new TokenPair("access", "refresh"));

        mvc.perform(post("/api/v1/auth/guest").with(r -> { r.setRemoteAddr("10.0.0.1"); return r; })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deviceKey\":\"ios-1\",\"platform\":\"IOS\",\"pushToken\":\"push-1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.refreshToken").value("refresh"));
    }

    @Test
    void sameIpIsLimitedPerHour() throws Exception {
        given(signUpGuestUseCase.signUpGuest("d", Platform.ANDROID, null)).willReturn(new TokenPair("a", "r"));
        for (int i = 0; i < GuestSignUpLimiter.MAX_PER_HOUR; i++) {
            mvc.perform(guest("10.0.0.2")).andExpect(status().isOk());
        }

        mvc.perform(guest("10.0.0.2"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));
        mvc.perform(guest("10.0.0.3")).andExpect(status().isOk());   // 다른 IP 는 따로 센다
    }

    @Test
    void missingPlatformIs400() throws Exception {
        mvc.perform(post("/api/v1/auth/guest").contentType(MediaType.APPLICATION_JSON).content("{\"deviceKey\":\"d\"}"))
                .andExpect(status().isBadRequest());
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder guest(String ip) {
        return post("/api/v1/auth/guest").with(r -> { r.setRemoteAddr(ip); return r; })
                .contentType(MediaType.APPLICATION_JSON).content("{\"deviceKey\":\"d\",\"platform\":\"ANDROID\"}");
    }
}
