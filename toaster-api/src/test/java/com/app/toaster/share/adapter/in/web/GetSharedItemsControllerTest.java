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
import com.app.toaster.share.application.port.in.GetSharedItemsUseCase;
import com.app.toaster.share.application.port.in.GetSharedItemsUseCase.SharedItemPage;
import java.util.List;

@ControllerTest(GetSharedItemsController.class)
class GetSharedItemsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetSharedItemsUseCase useCase;

    @Test
    void defaultsToFreshToasts() throws Exception {
        given(useCase.getItems(USER_ID, 5L, null, 20, false))
                .willReturn(new SharedItemPage(List.of(Fixtures.sharedItemView(3L, "https://a.com", false)), null));

        mvc.perform(get("/api/v1/shared-collections/5/items").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].readCount").value(2))
                .andExpect(jsonPath("$.items[0].readByMe").value(true));
    }

    @Test
    void burntBox() throws Exception {
        given(useCase.getItems(USER_ID, 5L, 10L, 5, true))
                .willReturn(new SharedItemPage(List.of(Fixtures.sharedItemView(3L, "https://a.com", true)), 3L));

        mvc.perform(get("/api/v1/shared-collections/5/items?burnt=true&cursor=10&size=5").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].burnt").value(true))
                .andExpect(jsonPath("$.nextCursor").value(3));
    }
}
