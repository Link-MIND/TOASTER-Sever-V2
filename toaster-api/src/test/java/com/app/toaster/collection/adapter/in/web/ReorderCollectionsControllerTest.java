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
import com.app.toaster.collection.application.port.in.ReorderCollectionsUseCase;
import com.app.toaster.collection.domain.CollectionErrorCode;
import java.util.List;

@ControllerTest(ReorderCollectionsController.class)
class ReorderCollectionsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ReorderCollectionsUseCase reorderCollectionsUseCase;

    @Test
    void reordersKeepingRequestOrder() throws Exception {
        mvc.perform(put("/api/v1/collections/order").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"collectionIds\":[3,1,2]}"))
                .andExpect(status().isNoContent());

        then(reorderCollectionsUseCase).should().reorder(USER_ID, List.of(3L, 1L, 2L));
    }

    @Test
    void mismatchedListIs400() throws Exception {
        willThrow(new BusinessException(CollectionErrorCode.INVALID_ORDER))
                .given(reorderCollectionsUseCase).reorder(USER_ID, List.of(1L));

        mvc.perform(put("/api/v1/collections/order").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"collectionIds\":[1]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ORDER"));
    }
}
