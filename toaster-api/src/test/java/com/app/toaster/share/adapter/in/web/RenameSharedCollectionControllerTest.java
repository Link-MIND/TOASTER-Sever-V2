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
import com.app.toaster.share.application.port.in.RenameSharedCollectionUseCase;

@ControllerTest(RenameSharedCollectionController.class)
class RenameSharedCollectionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    RenameSharedCollectionUseCase useCase;

    @Test
    void renames() throws Exception {
        mvc.perform(patch("/api/v1/shared-collections/5/title").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"제주\"}"))
                .andExpect(status().isNoContent());

        then(useCase).should().rename(USER_ID, 5L, "제주");
    }

    @Test
    void nonOwnerIs403() throws Exception {
        willThrow(new BusinessException(CommonErrorCode.FORBIDDEN)).given(useCase).rename(USER_ID, 5L, "제주");

        mvc.perform(patch("/api/v1/shared-collections/5/title").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"제주\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }
}
