package com.app.toaster.link.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.link.application.port.in.SearchLinksUseCase;
import com.app.toaster.link.application.port.in.SearchLinksUseCase.SearchLinksQuery;
import com.app.toaster.link.application.port.in.SearchLinksUseCase.SearchResult;
import com.app.toaster.support.ControllerTest;
import com.app.toaster.support.Fixtures;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(SearchLinksController.class)
class SearchLinksControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SearchLinksUseCase searchLinksUseCase;

    @Test
    void returnsMatchingLinksWithCursor() throws Exception {
        given(searchLinksUseCase.search(new SearchLinksQuery(USER_ID, "토스트", 50L, 10)))
                .willReturn(new SearchResult(List.of(Fixtures.linkView(7L, "https://a.com")), 7L));

        mvc.perform(get("/api/v1/links/search").param("q", "토스트").param("cursor", "50").param("size", "10")
                        .with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(7))
                .andExpect(jsonPath("$.items[0].title").value("OG 제목"))
                .andExpect(jsonPath("$.nextCursor").value(7));
    }

    @Test
    void missingKeywordIs400() throws Exception {
        mvc.perform(get("/api/v1/links/search").with(signedIn()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void blankKeywordIs400() throws Exception {
        given(searchLinksUseCase.search(any())).willThrow(new BusinessException(CommonErrorCode.INVALID_INPUT));

        mvc.perform(get("/api/v1/links/search").param("q", " ").with(signedIn()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mvc.perform(get("/api/v1/links/search").param("q", "a"))
                .andExpect(status().isUnauthorized());
    }
}
