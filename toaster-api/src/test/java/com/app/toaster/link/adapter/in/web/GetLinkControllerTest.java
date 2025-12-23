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
import com.app.toaster.link.application.port.in.GetLinkUseCase;
import com.app.toaster.link.domain.LinkErrorCode;

@ControllerTest(GetLinkController.class)
class GetLinkControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetLinkUseCase getLinkUseCase;

    @Test
    void returnsLinkWithPreview() throws Exception {
        given(getLinkUseCase.getLink(USER_ID, 7L)).willReturn(Fixtures.linkView(7L, "https://a.com/x"));

        mvc.perform(get("/api/v1/links/7").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://a.com/x"))
                .andExpect(jsonPath("$.read").value(false))
                .andExpect(jsonPath("$.preview.imageUrl").value("https://img/x.png"));
    }

    @Test
    void notFoundIs404() throws Exception {
        given(getLinkUseCase.getLink(USER_ID, 7L)).willThrow(new BusinessException(LinkErrorCode.LINK_NOT_FOUND));

        mvc.perform(get("/api/v1/links/7").with(signedIn()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LINK_NOT_FOUND"));
    }
}
