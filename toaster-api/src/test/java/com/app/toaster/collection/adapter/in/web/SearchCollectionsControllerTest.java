package com.app.toaster.collection.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.collection.application.port.in.SearchCollectionsUseCase;
import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.support.ControllerTest;
import com.app.toaster.support.Fixtures;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(SearchCollectionsController.class)
class SearchCollectionsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SearchCollectionsUseCase searchCollectionsUseCase;

    @Test
    void returnsMatchingCollections() throws Exception {
        given(searchCollectionsUseCase.search(USER_ID, "개발"))
                .willReturn(List.of(Fixtures.collection(1L, "개발 읽을거리", 0)));

        mvc.perform(get("/api/v1/collections/search").param("q", "개발").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].title").value("개발 읽을거리"));
    }

    @Test
    void blankKeywordIs400() throws Exception {
        given(searchCollectionsUseCase.search(USER_ID, " "))
                .willThrow(new BusinessException(CommonErrorCode.INVALID_INPUT));

        mvc.perform(get("/api/v1/collections/search").param("q", " ").with(signedIn()))
                .andExpect(status().isBadRequest());
    }
}
