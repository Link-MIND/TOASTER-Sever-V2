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
import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.share.application.port.in.GetSharedItemChangesUseCase;
import com.app.toaster.share.application.port.in.GetSharedItemChangesUseCase.SharedItemChanges;
import com.app.toaster.share.application.port.in.SharedItemView;
import java.util.List;

@ControllerTest(GetSharedItemChangesController.class)
class GetSharedItemChangesControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetSharedItemChangesUseCase useCase;

    @Test
    void returnsTombstones() throws Exception {
        SharedItemView alive = Fixtures.sharedItemView(3L, "https://a.com", false);
        SharedItemView removed = Fixtures.sharedItemView(4L, "https://b.com", false);
        removed = new SharedItemView(removed.item().delete(Fixtures.NOW), null, null, 0, false, false);
        SyncCursor next = new SyncCursor(Fixtures.NOW, 4L);
        given(useCase.getChanges(USER_ID, 5L, SyncCursor.INITIAL, 200))
                .willReturn(new SharedItemChanges(List.of(alive, removed), next, false));

        mvc.perform(get("/api/v1/shared-collections/5/items/changes").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].item.url").value("https://a.com"))
                .andExpect(jsonPath("$.items[1].deleted").value(true))
                .andExpect(jsonPath("$.items[1].item").doesNotExist())
                .andExpect(jsonPath("$.nextCursor").value(next.encode()));
    }
}
