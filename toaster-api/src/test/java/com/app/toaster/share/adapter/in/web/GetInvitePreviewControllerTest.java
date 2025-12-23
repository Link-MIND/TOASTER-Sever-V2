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
import com.app.toaster.share.application.port.in.GetInvitePreviewUseCase;
import com.app.toaster.share.application.port.in.GetInvitePreviewUseCase.InvitePreview;

@ControllerTest(GetInvitePreviewController.class)
class GetInvitePreviewControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetInvitePreviewUseCase useCase;

    @Test
    void worksWithoutLogin() throws Exception {
        given(useCase.preview("tok123")).willReturn(new InvitePreview("여행", "도리", 3, 12, MemberRole.EDITOR));

        mvc.perform(get("/api/v1/invites/tok123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.collectionTitle").value("여행"))
                .andExpect(jsonPath("$.ownerNickname").value("도리"))
                .andExpect(jsonPath("$.role").value("EDITOR"));
    }

    @Test
    void revokedInviteIs404() throws Exception {
        given(useCase.preview("old")).willThrow(new BusinessException(ShareErrorCode.INVITE_NOT_FOUND));

        mvc.perform(get("/api/v1/invites/old"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("INVITE_NOT_FOUND"));
    }
}
