package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.DEVICE_ID;
import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.support.ControllerTest;
import com.app.toaster.support.Fixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.app.toaster.identity.application.port.in.ReissueTokenUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.domain.IdentityErrorCode;

@ControllerTest(ReissueTokenController.class)
class ReissueTokenControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ReissueTokenUseCase reissueTokenUseCase;

    @Test
    void reissuesWithoutAccessToken() throws Exception {
        given(reissueTokenUseCase.reissue("old")).willReturn(new TokenPair("access", "new"));

        mvc.perform(post("/api/v1/auth/reissue").contentType(MediaType.APPLICATION_JSON).content("{\"refreshToken\":\"old\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.refreshToken").value("new"));
    }

    @Test
    void expiredRefreshTokenIs401() throws Exception {
        given(reissueTokenUseCase.reissue(any())).willThrow(new BusinessException(IdentityErrorCode.EXPIRED_REFRESH_TOKEN));

        mvc.perform(post("/api/v1/auth/reissue").contentType(MediaType.APPLICATION_JSON).content("{\"refreshToken\":\"old\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("EXPIRED_REFRESH_TOKEN"));
    }

    @Test
    void blankRefreshTokenIs400() throws Exception {
        mvc.perform(post("/api/v1/auth/reissue").contentType(MediaType.APPLICATION_JSON).content("{\"refreshToken\":\" \"}"))
                .andExpect(status().isBadRequest());
    }
}
