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
import com.app.toaster.link.application.port.in.GetLinksUseCase;
import com.app.toaster.link.application.port.in.GetLinksUseCase.CollectionFilter;
import com.app.toaster.link.application.port.in.GetLinksUseCase.GetLinksQuery;
import com.app.toaster.link.application.port.in.GetLinksUseCase.LinkPage;
import java.util.List;

@ControllerTest(GetLinksController.class)
class GetLinksControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetLinksUseCase getLinksUseCase;

    @Test
    void defaultsToAllLinks() throws Exception {
        given(getLinksUseCase.getLinks(new GetLinksQuery(USER_ID, null, 20, null, new CollectionFilter.Any())))
                .willReturn(new LinkPage(List.of(Fixtures.linkView(7L, "https://a.com")), 7L));

        mvc.perform(get("/api/v1/links").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(7))
                .andExpect(jsonPath("$.nextCursor").value(7));
    }

    @Test
    void filtersByCollectionAndReadStatus() throws Exception {
        given(getLinksUseCase.getLinks(new GetLinksQuery(USER_ID, 50L, 10, false, new CollectionFilter.In(3L))))
                .willReturn(new LinkPage(List.of(), null));

        mvc.perform(get("/api/v1/links?collectionId=3&read=false&cursor=50&size=10").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void filtersUnassigned() throws Exception {
        given(getLinksUseCase.getLinks(new GetLinksQuery(USER_ID, null, 20, null, new CollectionFilter.Unassigned())))
                .willReturn(new LinkPage(List.of(), null));

        mvc.perform(get("/api/v1/links?unassigned=true").with(signedIn()))
                .andExpect(status().isOk());
    }

    @Test
    void collectionAndUnassignedTogetherIs400() throws Exception {
        mvc.perform(get("/api/v1/links?collectionId=3&unassigned=true").with(signedIn()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }
}
