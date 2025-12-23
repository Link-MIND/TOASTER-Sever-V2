package com.app.toaster.legacy.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.legacy.application.port.in.LegacySearchUseCase;
import com.app.toaster.legacy.application.port.in.LegacySearchUseCase.FoundCategory;
import com.app.toaster.legacy.application.port.in.LegacySearchUseCase.SearchResult;
import com.app.toaster.legacy.application.port.in.LegacyToast;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(LegacySearchController.class)
class LegacySearchControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LegacySearchUseCase legacySearchUseCase;

    @Test
    void searchMatchesOldAndroidDto() throws Exception {
        given(legacySearchUseCase.search(USER_ID, "개발")).willReturn(Optional.of(new SearchResult("개발",
                List.of(new LegacyToast(9L, "개발 글", "https://a.com", false, null, null)),
                List.of(new FoundCategory(5L, "개발", 4)))));

        mvc.perform(get("/main/search").param("query", "개발").with(signedIn()))
                .andExpect(content().json("""
                        {"code":200,"message":"검색 성공","data":{"keyword":"개발",
                          "toasts":[{"toastId":9,"toastTitle":"개발 글","linkUrl":"https://a.com","isRead":false,
                                     "categoryTitle":null,"thumbnailUrl":null}],
                          "categories":[{"categoryId":5,"title":"개발","toastNum":4}]}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void nothingFoundIsHttp200WithCode204LikeLegacy() throws Exception {
        given(legacySearchUseCase.search(USER_ID, "없음")).willReturn(Optional.empty());

        mvc.perform(get("/main/search").param("query", "없음").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"code\":204,\"message\":\"검색에 성공했지만 조회된 내용이 없습니다.\",\"data\":null}",
                        JsonCompareMode.STRICT));
    }
}
