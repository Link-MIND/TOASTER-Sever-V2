package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.ChangeAvatarUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(ChangeAvatarController.class)
class ChangeAvatarControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ChangeAvatarUseCase changeAvatarUseCase;

    @Test
    void choosesAvatar() throws Exception {
        given(changeAvatarUseCase.changeAvatar(USER_ID, "jam")).willReturn(new MyProfile(USER_ID, "도리",
                "https://toaster.test/avatars/jam.png", "jam", List.of(SocialProvider.KAKAO)));

        mvc.perform(patch("/api/v1/users/me/avatar").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"avatar\":\"jam\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatar").value("jam"))
                .andExpect(jsonPath("$.profileImageUrl").value("https://toaster.test/avatars/jam.png"));
    }

    @Test
    void nullClearsAvatar() throws Exception {
        given(changeAvatarUseCase.changeAvatar(org.mockito.ArgumentMatchers.eq(USER_ID), isNull()))
                .willReturn(new MyProfile(USER_ID, "도리", null, null, List.of()));

        mvc.perform(patch("/api/v1/users/me/avatar").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"avatar\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatar").doesNotExist());
    }

    @Test
    void unknownAvatarIs400() throws Exception {
        given(changeAvatarUseCase.changeAvatar(USER_ID, "selfie"))
                .willThrow(new BusinessException(IdentityErrorCode.INVALID_AVATAR));

        mvc.perform(patch("/api/v1/users/me/avatar").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"avatar\":\"selfie\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_AVATAR"));
    }
}
