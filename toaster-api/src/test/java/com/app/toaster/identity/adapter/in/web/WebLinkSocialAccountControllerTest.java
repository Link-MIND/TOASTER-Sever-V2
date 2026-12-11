package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.in.LinkSocialAccountUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(WebLinkSocialAccountController.class)
class WebLinkSocialAccountControllerTest {

    private static final String REDIRECT = "https://toaster.test/auth/kakao/callback";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LinkSocialAccountUseCase linkSocialAccountUseCase;

    @Test
    void kakaoAuthorizationCode() throws Exception {
        SocialCredential code = new SocialCredential.AuthorizationCode("code-1", REDIRECT);
        given(linkSocialAccountUseCase.link(USER_ID, SocialProvider.KAKAO, code))
                .willReturn(new MyProfile(USER_ID, "카카오닉", null, null, List.of(SocialProvider.KAKAO)));

        mvc.perform(post("/api/v1/auth/web/link").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"KAKAO\",\"code\":\"code-1\",\"redirectUri\":\"" + REDIRECT + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.providers[0]").value("KAKAO"));
    }

    @Test
    void appleIdToken() throws Exception {
        given(linkSocialAccountUseCase.link(USER_ID, SocialProvider.APPLE, new SocialCredential.Token("id-token")))
                .willReturn(new MyProfile(USER_ID, "게스트", null, null, List.of(SocialProvider.APPLE)));

        mvc.perform(post("/api/v1/auth/web/link").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"APPLE\",\"idToken\":\"id-token\"}"))
                .andExpect(status().isOk());

        then(linkSocialAccountUseCase).should().link(USER_ID, SocialProvider.APPLE, new SocialCredential.Token("id-token"));
    }

    @Test
    void missingCredentialIs400() throws Exception {
        mvc.perform(post("/api/v1/auth/web/link").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"KAKAO\"}"))
                .andExpect(status().isBadRequest());
    }
}
