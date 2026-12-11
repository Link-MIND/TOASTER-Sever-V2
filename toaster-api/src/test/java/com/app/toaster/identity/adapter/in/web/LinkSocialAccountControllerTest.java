package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.LinkSocialAccountUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(LinkSocialAccountController.class)
class LinkSocialAccountControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LinkSocialAccountUseCase linkSocialAccountUseCase;

    @Test
    void linksWithSocialTokenAndReturnsProfile() throws Exception {
        given(linkSocialAccountUseCase.link(USER_ID, SocialProvider.KAKAO, new SocialCredential.Token("kakao-token")))
                .willReturn(new MyProfile(USER_ID, "카카오닉", null, null, List.of(SocialProvider.KAKAO)));

        mvc.perform(post("/api/v1/auth/link").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"KAKAO\",\"socialToken\":\"kakao-token\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"userId":1,"nickname":"카카오닉","profileImageUrl":null,"avatar":null,"providers":["KAKAO"]}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void socialAccountOfAnotherUserIs409() throws Exception {
        given(linkSocialAccountUseCase.link(any(Long.class), any(), any()))
                .willThrow(new BusinessException(IdentityErrorCode.SOCIAL_ACCOUNT_IN_USE));

        mvc.perform(post("/api/v1/auth/link").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"KAKAO\",\"socialToken\":\"t\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SOCIAL_ACCOUNT_IN_USE"));
    }

    @Test
    void requiresSignIn() throws Exception {
        mvc.perform(post("/api/v1/auth/link").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"KAKAO\",\"socialToken\":\"t\"}"))
                .andExpect(status().isUnauthorized());
    }
}
