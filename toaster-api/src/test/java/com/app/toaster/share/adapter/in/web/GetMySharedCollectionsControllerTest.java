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
import com.app.toaster.share.application.port.in.GetMySharedCollectionsUseCase;
import java.util.List;

@ControllerTest(GetMySharedCollectionsController.class)
class GetMySharedCollectionsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetMySharedCollectionsUseCase useCase;

    @Test
    void listsMine() throws Exception {
        given(useCase.getMine(USER_ID)).willReturn(List.of(Fixtures.sharedCollection(5L, "여행", MemberRole.EDITOR)));

        mvc.perform(get("/api/v1/shared-collections").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title").value("여행"))
                .andExpect(jsonPath("$.items[0].myRole").value("EDITOR"))
                .andExpect(jsonPath("$.items[0].memberCount").value(3));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mvc.perform(get("/api/v1/shared-collections")).andExpect(status().isUnauthorized());
    }
}
