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
import com.app.toaster.identity.application.port.in.SignInCommand;
import com.app.toaster.identity.application.port.in.SignInResult;
import com.app.toaster.identity.application.port.in.SignInUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.Platform;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;

@ControllerTest(SignInController.class)
class SignInControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SignInUseCase signInUseCase;

    @Test
    void signsInWithoutAuthentication() throws Exception {
        SignInCommand command = new SignInCommand(SocialProvider.KAKAO, new SocialCredential.Token("kakao-token"), "device-1",
                Platform.MACOS, "push");
        given(signInUseCase.signIn(command)).willReturn(new SignInResult(1L, new TokenPair("access", "refresh"), true));

        mvc.perform(post("/api/v1/auth/sign-in").contentType(MediaType.APPLICATION_JSON).content("""
                        {"provider":"KAKAO","socialToken":"kakao-token","deviceKey":"device-1","platform":"MACOS","pushToken":"push"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.refreshToken").value("refresh"))
                .andExpect(jsonPath("$.newUser").value(true));
    }

    @Test
    void rejectsUnknownPlatform() throws Exception {
        mvc.perform(post("/api/v1/auth/sign-in").contentType(MediaType.APPLICATION_JSON).content("""
                        {"provider":"KAKAO","socialToken":"t","deviceKey":"d","platform":"WINDOWS"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void invalidSocialTokenIs401() throws Exception {
        given(signInUseCase.signIn(any())).willThrow(new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN));

        mvc.perform(post("/api/v1/auth/sign-in").contentType(MediaType.APPLICATION_JSON).content("""
                        {"provider":"APPLE","socialToken":"bad","deviceKey":"d","platform":"IOS"}
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_SOCIAL_TOKEN"));
    }
}
