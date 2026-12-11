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
import com.app.toaster.identity.application.port.in.GetMyProfileUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialProvider;
import java.util.List;

@ControllerTest(GetMyProfileController.class)
class GetMyProfileControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetMyProfileUseCase getMyProfileUseCase;

    @Test
    void returnsProfile() throws Exception {
        given(getMyProfileUseCase.getMyProfile(USER_ID))
                .willReturn(new MyProfile(USER_ID, "도리", null, null, List.of(SocialProvider.KAKAO)));

        mvc.perform(get("/api/v1/users/me").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("도리"))
                .andExpect(jsonPath("$.providers[0]").value("KAKAO"));
    }

    @Test
    void missingUserIs404() throws Exception {
        given(getMyProfileUseCase.getMyProfile(USER_ID)).willThrow(new BusinessException(IdentityErrorCode.USER_NOT_FOUND));

        mvc.perform(get("/api/v1/users/me").with(signedIn()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }
}
