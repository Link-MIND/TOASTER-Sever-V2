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
import com.app.toaster.share.application.port.in.CreateSharedCollectionUseCase;

@ControllerTest(CreateSharedCollectionController.class)
class CreateSharedCollectionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CreateSharedCollectionUseCase useCase;

    @Test
    void createsAsOwner() throws Exception {
        given(useCase.create(USER_ID, "여행")).willReturn(Fixtures.sharedCollection(5L, "여행", MemberRole.OWNER));

        mvc.perform(post("/api/v1/shared-collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"여행\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.myRole").value("OWNER"));
    }

    @Test
    void blankTitleIs400() throws Exception {
        mvc.perform(post("/api/v1/shared-collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
