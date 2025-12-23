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
import com.app.toaster.collection.application.port.in.CreateCollectionUseCase;
import com.app.toaster.collection.domain.CollectionErrorCode;

@ControllerTest(CreateCollectionController.class)
class CreateCollectionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CreateCollectionUseCase createCollectionUseCase;

    @Test
    void createsAndReturns201() throws Exception {
        given(createCollectionUseCase.create(USER_ID, "개발")).willReturn(Fixtures.collection(5L, "개발", 2));

        mvc.perform(post("/api/v1/collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"개발\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.sortOrder").value(2));
    }

    @Test
    void duplicatedTitleIs409() throws Exception {
        given(createCollectionUseCase.create(USER_ID, "개발"))
                .willThrow(new BusinessException(CollectionErrorCode.DUPLICATED_TITLE));

        mvc.perform(post("/api/v1/collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"개발\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATED_TITLE"));
    }

    @Test
    void blankTitleIs400() throws Exception {
        mvc.perform(post("/api/v1/collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
