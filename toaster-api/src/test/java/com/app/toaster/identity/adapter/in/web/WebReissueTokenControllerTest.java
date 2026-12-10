package com.app.toaster.identity.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.BDDMockito.given;

import com.app.toaster.identity.application.port.in.ReissueTokenUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.support.ControllerTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest({WebReissueTokenController.class, WebSession.class})
class WebReissueTokenControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ReissueTokenUseCase reissueTokenUseCase;

    @Test
    void reissuesFromCookieAndRotatesIt() throws Exception {
        given(reissueTokenUseCase.reissue("old")).willReturn(new TokenPair("access", "new"));

        String cookie = mvc.perform(post("/api/v1/auth/web/reissue").header(HttpHeaders.ORIGIN, "https://toaster.test")
                        .cookie(new Cookie("toaster_rt", "old")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE);

        assertThat(cookie).startsWith("toaster_rt=new;");
    }

    @Test
    void missingCookieIs401() throws Exception {
        mvc.perform(post("/api/v1/auth/web/reissue").header(HttpHeaders.ORIGIN, "https://toaster.test"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"));
    }

    @Test
    void missingOriginIs403() throws Exception {
        mvc.perform(post("/api/v1/auth/web/reissue").cookie(new Cookie("toaster_rt", "old")))
                .andExpect(status().isForbidden());
    }
}
