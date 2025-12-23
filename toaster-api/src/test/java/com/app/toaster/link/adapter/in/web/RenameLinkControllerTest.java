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
import com.app.toaster.link.application.port.in.RenameLinkUseCase;
import com.app.toaster.link.domain.LinkErrorCode;

@ControllerTest(RenameLinkController.class)
class RenameLinkControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    RenameLinkUseCase renameLinkUseCase;

    @Test
    void renames() throws Exception {
        mvc.perform(patch("/api/v1/links/7/title").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"새 제목\"}"))
                .andExpect(status().isNoContent());

        then(renameLinkUseCase).should().rename(USER_ID, 7L, "새 제목");
    }

    @Test
    void tooLongTitleIs400() throws Exception {
        willThrow(new BusinessException(LinkErrorCode.INVALID_TITLE)).given(renameLinkUseCase).rename(USER_ID, 7L, "x");

        mvc.perform(patch("/api/v1/links/7/title").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_TITLE"));
    }
}
