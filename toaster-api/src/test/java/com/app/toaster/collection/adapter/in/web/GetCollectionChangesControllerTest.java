package com.app.toaster.collection.adapter.in.web;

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
import com.app.toaster.collection.application.port.in.GetCollectionChangesUseCase;
import com.app.toaster.collection.application.port.in.GetCollectionChangesUseCase.CollectionChanges;
import com.app.toaster.common.sync.SyncCursor;
import java.util.List;

@ControllerTest(GetCollectionChangesController.class)
class GetCollectionChangesControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetCollectionChangesUseCase getCollectionChangesUseCase;

    @Test
    void returnsTombstonesForDeletedCollections() throws Exception {
        SyncCursor since = new SyncCursor(Fixtures.NOW, 1L);
        SyncCursor next = new SyncCursor(Fixtures.NOW, 6L);
        given(getCollectionChangesUseCase.getChanges(USER_ID, since, 50)).willReturn(new CollectionChanges(
                List.of(Fixtures.collection(5L, "a", 0), Fixtures.collection(6L, "b", 1).delete(Fixtures.NOW)), next, true));

        mvc.perform(get("/api/v1/collections/changes?size=50&since=" + since.encode()).with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].collection.title").value("a"))
                .andExpect(jsonPath("$.items[1].deleted").value(true))
                .andExpect(jsonPath("$.items[1].collection").doesNotExist())
                .andExpect(jsonPath("$.nextCursor").value(next.encode()))
                .andExpect(jsonPath("$.hasMore").value(true));
    }
}
