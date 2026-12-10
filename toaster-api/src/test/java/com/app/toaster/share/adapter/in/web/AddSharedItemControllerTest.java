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
import com.app.toaster.share.application.port.in.AddSharedItemUseCase;

@ControllerTest(AddSharedItemController.class)
class AddSharedItemControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    AddSharedItemUseCase useCase;

    @Test
    void addsItemWithBurnDeadline() throws Exception {
        given(useCase.add(USER_ID, 5L, "https://a.com", null)).willReturn(Fixtures.sharedItemView(3L, "https://a.com", false));

        mvc.perform(post("/api/v1/shared-collections/5/items").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"url\":\"https://a.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("OG 제목"))
                .andExpect(jsonPath("$.addedBy.nickname").value("토토"))
                .andExpect(jsonPath("$.burnsAt").value("2026-11-05T00:00:00Z"))
                .andExpect(jsonPath("$.saved").value(false))
                .andExpect(jsonPath("$.burnt").value(false));
    }

    @Test
    void viewerIs403() throws Exception {
        given(useCase.add(USER_ID, 5L, "https://a.com", null)).willThrow(new BusinessException(CommonErrorCode.FORBIDDEN));

        mvc.perform(post("/api/v1/shared-collections/5/items").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"url\":\"https://a.com\"}"))
                .andExpect(status().isForbidden());
    }
}
