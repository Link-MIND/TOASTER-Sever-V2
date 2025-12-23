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
import com.app.toaster.share.application.port.in.RemoveSharedMemberUseCase;

@ControllerTest(RemoveSharedMemberController.class)
class RemoveSharedMemberControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    RemoveSharedMemberUseCase useCase;

    @Test
    void removesMember() throws Exception {
        mvc.perform(delete("/api/v1/shared-collections/5/members/7").with(signedIn()))
                .andExpect(status().isNoContent());

        then(useCase).should().remove(USER_ID, 5L, 7L);
    }

    @Test
    void cannotRemoveOwner() throws Exception {
        willThrow(new BusinessException(ShareErrorCode.CANNOT_REMOVE_OWNER)).given(useCase).remove(USER_ID, 5L, USER_ID);

        mvc.perform(delete("/api/v1/shared-collections/5/members/" + USER_ID).with(signedIn()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CANNOT_REMOVE_OWNER"));
    }
}
