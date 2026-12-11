package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.ChangeNicknameUseCase;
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

@ControllerTest(ChangeNicknameController.class)
class ChangeNicknameControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ChangeNicknameUseCase changeNicknameUseCase;

    @Test
    void changesNicknameAndReturnsProfile() throws Exception {
        given(changeNicknameUseCase.changeNickname(USER_ID, "새 이름"))
                .willReturn(new MyProfile(USER_ID, "새 이름", null, null, List.of(SocialProvider.KAKAO)));

        mvc.perform(patch("/api/v1/users/me/nickname").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nickname\":\"새 이름\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("새 이름"));
    }

    @Test
    void invalidNicknameIs400() throws Exception {
        given(changeNicknameUseCase.changeNickname(anyLong(), anyString()))
                .willThrow(new BusinessException(IdentityErrorCode.INVALID_NICKNAME));

        mvc.perform(patch("/api/v1/users/me/nickname").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nickname\":\"열한글자가넘는긴닉네임\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_NICKNAME"));
    }

    @Test
    void missingNicknameIs400() throws Exception {
        mvc.perform(patch("/api/v1/users/me/nickname").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(patch("/api/v1/users/me/nickname")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nickname\":\"이름\"}"))
                .andExpect(status().isUnauthorized());
    }
}
