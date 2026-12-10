package com.app.toaster.link.adapter.in.web;

import static com.app.toaster.support.AuthRequests.DEVICE_ID;
import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.support.ControllerTest;
import com.app.toaster.support.Fixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.link.application.port.in.GetLinkChangesUseCase;
import com.app.toaster.link.application.port.in.GetLinkChangesUseCase.LinkChanges;
import com.app.toaster.link.application.port.in.LinkView;
import java.util.List;

@ControllerTest(GetLinkChangesController.class)
class GetLinkChangesControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetLinkChangesUseCase getLinkChangesUseCase;

    @Test
    void returnsTombstonesForDeletedLinks() throws Exception {
        LinkView alive = Fixtures.linkView(7L, "https://a.com");
        LinkView deleted = new LinkView(Fixtures.link(8L, "https://b.com", java.util.Set.of()).delete(Fixtures.NOW), null);
        SyncCursor next = new SyncCursor(Fixtures.NOW, 8L);
        given(getLinkChangesUseCase.getChanges(USER_ID, SyncCursor.INITIAL, 200))
                .willReturn(new LinkChanges(List.of(alive, deleted), next, false));

        mvc.perform(get("/api/v1/links/changes").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].deleted").value(false))
                .andExpect(jsonPath("$.items[0].link.collectionIds.length()").value(2))
                .andExpect(jsonPath("$.items[1].id").value(8))
                .andExpect(jsonPath("$.items[1].deleted").value(true))
                .andExpect(jsonPath("$.items[1].link").doesNotExist())
                .andExpect(jsonPath("$.nextCursor").value(next.encode()))
                .andExpect(jsonPath("$.hasMore").value(false));
    }

    @Test
    void invalidCursorIs400() throws Exception {
        mvc.perform(get("/api/v1/links/changes?since=@@@").with(signedIn()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_CURSOR"));
    }
}
