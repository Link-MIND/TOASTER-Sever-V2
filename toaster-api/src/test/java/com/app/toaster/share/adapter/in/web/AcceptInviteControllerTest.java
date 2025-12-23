package com.app.toaster.share.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.support.ControllerTest;
import com.app.toaster.support.Fixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.app.toaster.share.application.port.in.AcceptInviteUseCase;
import com.app.toaster.share.application.port.in.AcceptInviteUseCase.AcceptedInvite;

@ControllerTest(AcceptInviteController.class)
class AcceptInviteControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    AcceptInviteUseCase useCase;

    @Test
    void joins() throws Exception {
        given(useCase.accept(USER_ID, "tok123")).willReturn(new AcceptedInvite(5L, MemberRole.VIEWER));

        mvc.perform(post("/api/v1/invites/tok123/accept").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.collectionId").value(5))
                .andExpect(jsonPath("$.role").value("VIEWER"));
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(post("/api/v1/invites/tok123/accept")).andExpect(status().isUnauthorized());
    }

    @Test
    void fullCollectionIs409() throws Exception {
        given(useCase.accept(USER_ID, "tok123")).willThrow(new BusinessException(ShareErrorCode.MEMBER_LIMIT_EXCEEDED));

        mvc.perform(post("/api/v1/invites/tok123/accept").with(signedIn()))
                .andExpect(status().isConflict());
    }
}
