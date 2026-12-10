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
import com.app.toaster.share.application.port.in.CreateInviteUseCase;
import com.app.toaster.share.domain.Invite;

@ControllerTest({CreateInviteController.class, InviteUrls.class})
class CreateInviteControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CreateInviteUseCase useCase;

    @Test
    void returnsShareableUrl() throws Exception {
        given(useCase.create(USER_ID, 5L, MemberRole.EDITOR))
                .willReturn(new Invite(9L, 5L, "tok123", MemberRole.EDITOR, USER_ID, Fixtures.NOW,
                Fixtures.NOW.plus(Invite.TTL), null));

        mvc.perform(post("/api/v1/shared-collections/5/invites").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"EDITOR\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value("https://toaster.test/i/tok123"))
                .andExpect(jsonPath("$.role").value("EDITOR"))
                .andExpect(jsonPath("$.expiresAt").value(Fixtures.NOW.plus(Invite.TTL).toString()));
    }

    @Test
    void ownerRoleIs400() throws Exception {
        given(useCase.create(USER_ID, 5L, MemberRole.OWNER))
                .willThrow(new BusinessException(ShareErrorCode.INVALID_INVITE_ROLE));

        mvc.perform(post("/api/v1/shared-collections/5/invites").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"OWNER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INVITE_ROLE"));
    }

    @Test
    void missingRoleIs400() throws Exception {
        mvc.perform(post("/api/v1/shared-collections/5/invites").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}
