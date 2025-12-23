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
import com.app.toaster.collection.application.port.in.GetCollectionsUseCase;
import com.app.toaster.collection.application.port.in.GetCollectionsUseCase.CollectionSort;
import java.util.List;

@ControllerTest(GetCollectionsController.class)
class GetCollectionsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetCollectionsUseCase getCollectionsUseCase;

    @Test
    void defaultsToManualOrder() throws Exception {
        given(getCollectionsUseCase.getCollections(USER_ID, CollectionSort.MANUAL))
                .willReturn(List.of(Fixtures.collection(1L, "a", 0), Fixtures.collection(2L, "b", 1)));

        mvc.perform(get("/api/v1/collections").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].title").value("a"));
    }

    @Test
    void supportsRecentlyOpened() throws Exception {
        given(getCollectionsUseCase.getCollections(USER_ID, CollectionSort.RECENTLY_OPENED)).willReturn(List.of());

        mvc.perform(get("/api/v1/collections?sort=RECENTLY_OPENED").with(signedIn()))
                .andExpect(status().isOk());
    }

    @Test
    void unknownSortIs400() throws Exception {
        mvc.perform(get("/api/v1/collections?sort=NAME").with(signedIn()))
                .andExpect(status().isBadRequest());
    }
}
