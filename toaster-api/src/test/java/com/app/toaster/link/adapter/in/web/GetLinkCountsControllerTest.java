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
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.CollectionCount;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.Count;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.LinkCounts;
import java.util.List;

@ControllerTest(GetLinkCountsController.class)
class GetLinkCountsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetLinkCountsUseCase getLinkCountsUseCase;

    @Test
    void returnsAllUnassignedAndPerCollectionCounts() throws Exception {
        given(getLinkCountsUseCase.getCounts(USER_ID)).willReturn(new LinkCounts(
                new Count(10, 4), new Count(3, 1), List.of(new CollectionCount(2L, new Count(7, 3)))));

        mvc.perform(get("/api/v1/links/counts").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all.total").value(10))
                .andExpect(jsonPath("$.all.unread").value(4))
                .andExpect(jsonPath("$.unassigned.total").value(3))
                .andExpect(jsonPath("$.collections[0].collectionId").value(2))
                .andExpect(jsonPath("$.collections[0].count.unread").value(3));
    }
}
