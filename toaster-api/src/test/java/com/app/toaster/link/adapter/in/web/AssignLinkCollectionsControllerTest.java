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
import com.app.toaster.link.application.port.in.AssignLinkCollectionsUseCase;
import com.app.toaster.link.domain.LinkErrorCode;
import java.util.Set;

@ControllerTest(AssignLinkCollectionsController.class)
class AssignLinkCollectionsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    AssignLinkCollectionsUseCase assignLinkCollectionsUseCase;

    @Test
    void replacesCollections() throws Exception {
        mvc.perform(put("/api/v1/links/7/collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"collectionIds\":[1,2]}"))
                .andExpect(status().isNoContent());

        then(assignLinkCollectionsUseCase).should().assign(USER_ID, 7L, Set.of(1L, 2L));
    }

    @Test
    void emptySetMeansUnassigned() throws Exception {
        mvc.perform(put("/api/v1/links/7/collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"collectionIds\":[]}"))
                .andExpect(status().isNoContent());

        then(assignLinkCollectionsUseCase).should().assign(USER_ID, 7L, Set.of());
    }

    @Test
    void missingBodyFieldIs400AndForeignCollectionIs404() throws Exception {
        mvc.perform(put("/api/v1/links/7/collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        willThrow(new BusinessException(LinkErrorCode.COLLECTION_NOT_FOUND))
                .given(assignLinkCollectionsUseCase).assign(USER_ID, 7L, Set.of(99L));
        mvc.perform(put("/api/v1/links/7/collections").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"collectionIds\":[99]}"))
                .andExpect(status().isNotFound());
    }
}
