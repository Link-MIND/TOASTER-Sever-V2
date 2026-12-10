package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.DEVICE_ID;
import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.in.SignOutUseCase;
import com.app.toaster.support.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest({WebSignOutController.class, WebSession.class})
class WebSignOutControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SignOutUseCase signOutUseCase;

    @Test
    void signsOutAndClearsCookie() throws Exception {
        String cookie = mvc.perform(post("/api/v1/auth/web/sign-out").with(signedIn())
                        .header(HttpHeaders.ORIGIN, "https://toaster.test"))
                .andExpect(status().isNoContent())
                .andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE);

        then(signOutUseCase).should().signOut(USER_ID, DEVICE_ID);
        assertThat(cookie).startsWith("toaster_rt=;").contains("Max-Age=0");
    }

    @Test
    void requiresAccessToken() throws Exception {
        mvc.perform(post("/api/v1/auth/web/sign-out").header(HttpHeaders.ORIGIN, "https://toaster.test"))
                .andExpect(status().isUnauthorized());
    }
}
