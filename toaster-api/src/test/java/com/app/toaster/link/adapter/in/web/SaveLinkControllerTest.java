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
import com.app.toaster.link.application.port.in.SaveLinkCommand;
import com.app.toaster.link.application.port.in.SaveLinkUseCase;
import com.app.toaster.link.domain.LinkErrorCode;
import java.util.Set;

@ControllerTest(SaveLinkController.class)
class SaveLinkControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SaveLinkUseCase saveLinkUseCase;

    @Test
    void savesIntoCollections() throws Exception {
        given(saveLinkUseCase.save(new SaveLinkCommand(USER_ID, "https://a.com", null, Set.of(2L, 3L))))
                .willReturn(Fixtures.linkView(7L, "https://a.com"));

        mvc.perform(post("/api/v1/links").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://a.com\",\"collectionIds\":[3,2]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.title").value("OG 제목"))
                .andExpect(jsonPath("$.collectionIds[0]").value(2))
                .andExpect(jsonPath("$.collectionIds[1]").value(3))
                .andExpect(jsonPath("$.preview.frameable").value(true));
    }

    @Test
    void collectionIdsAreOptional() throws Exception {
        given(saveLinkUseCase.save(new SaveLinkCommand(USER_ID, "https://a.com", "제목", Set.of())))
                .willReturn(Fixtures.linkView(7L, "https://a.com"));

        mvc.perform(post("/api/v1/links").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://a.com\",\"title\":\"제목\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void foreignCollectionIs404() throws Exception {
        given(saveLinkUseCase.save(any())).willThrow(new BusinessException(LinkErrorCode.COLLECTION_NOT_FOUND));

        mvc.perform(post("/api/v1/links").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://a.com\",\"collectionIds\":[99]}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COLLECTION_NOT_FOUND"));
    }

    @Test
    void blankUrlIs400AndAnonymousIs401() throws Exception {
        mvc.perform(post("/api/v1/links").with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"url\":\"\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/links").contentType(MediaType.APPLICATION_JSON).content("{\"url\":\"https://a.com\"}"))
                .andExpect(status().isUnauthorized());
    }
}
