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
import com.app.toaster.collection.application.port.in.RenameCollectionUseCase;
import com.app.toaster.collection.domain.CollectionErrorCode;

@ControllerTest(RenameCollectionController.class)
class RenameCollectionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    RenameCollectionUseCase renameCollectionUseCase;

    @Test
    void renames() throws Exception {
        mvc.perform(patch("/api/v1/collections/5/title").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"공부\"}"))
                .andExpect(status().isNoContent());

        then(renameCollectionUseCase).should().rename(USER_ID, 5L, "공부");
    }

    @Test
    void duplicatedTitleIs409() throws Exception {
        willThrow(new BusinessException(CollectionErrorCode.DUPLICATED_TITLE))
                .given(renameCollectionUseCase).rename(USER_ID, 5L, "개발");

        mvc.perform(patch("/api/v1/collections/5/title").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"개발\"}"))
                .andExpect(status().isConflict());
    }
}
