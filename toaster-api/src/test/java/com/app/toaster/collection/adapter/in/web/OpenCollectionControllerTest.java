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
import com.app.toaster.collection.application.port.in.OpenCollectionUseCase;
import com.app.toaster.collection.domain.CollectionErrorCode;

@ControllerTest(OpenCollectionController.class)
class OpenCollectionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    OpenCollectionUseCase openCollectionUseCase;

    @Test
    void recordsOpen() throws Exception {
        mvc.perform(post("/api/v1/collections/5/open").with(signedIn()))
                .andExpect(status().isNoContent());

        then(openCollectionUseCase).should().open(USER_ID, 5L);
    }

    @Test
    void foreignCollectionIs404() throws Exception {
        willThrow(new BusinessException(CollectionErrorCode.COLLECTION_NOT_FOUND))
                .given(openCollectionUseCase).open(USER_ID, 5L);

        mvc.perform(post("/api/v1/collections/5/open").with(signedIn()))
                .andExpect(status().isNotFound());
    }
}
