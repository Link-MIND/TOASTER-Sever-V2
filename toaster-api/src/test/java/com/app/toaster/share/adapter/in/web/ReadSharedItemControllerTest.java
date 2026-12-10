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
import com.app.toaster.share.application.port.in.ReadSharedItemUseCase;

@ControllerTest(ReadSharedItemController.class)
class ReadSharedItemControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ReadSharedItemUseCase useCase;

    @Test
    void recordsRead() throws Exception {
        mvc.perform(post("/api/v1/shared-collections/5/items/3/read").with(signedIn()))
                .andExpect(status().isNoContent());

        then(useCase).should().read(USER_ID, 5L, 3L);
    }

    @Test
    void missingItemIs404() throws Exception {
        willThrow(new BusinessException(ShareErrorCode.ITEM_NOT_FOUND)).given(useCase).read(USER_ID, 5L, 3L);

        mvc.perform(post("/api/v1/shared-collections/5/items/3/read").with(signedIn()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ITEM_NOT_FOUND"));
    }
}
