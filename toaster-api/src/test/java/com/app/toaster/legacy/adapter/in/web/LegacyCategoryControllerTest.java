package com.app.toaster.legacy.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase.Categories;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase.CategoryLinks;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase.Duplicated;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase.Filter;
import com.app.toaster.legacy.application.port.in.LegacyToast;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.LegacyCategory;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(LegacyCategoryController.class)
class LegacyCategoryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LegacyCategoryUseCase legacyCategoryUseCase;

    @Test
    void createReturns201WithoutData() throws Exception {
        mvc.perform(post("/category").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"categoryTitle\":\"개발\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().json("{\"code\":201,\"message\":\"새 카테고리 추가 성공\",\"data\":null}", JsonCompareMode.STRICT));
        then(legacyCategoryUseCase).should().create(USER_ID, "개발");
    }

    @Test
    void deleteTakesIdsFromQuery() throws Exception {
        mvc.perform(delete("/category").param("deleteCategoryDto", "3").with(signedIn()))
                .andExpect(status().isOk());
        then(legacyCategoryUseCase).should().delete(USER_ID, List.of(3L));
    }

    @Test
    void allMatchesOldAndroidDto() throws Exception {
        given(legacyCategoryUseCase.all(USER_ID)).willReturn(new Categories(12, List.of(new LegacyCategory(5L, "개발", 4))));

        mvc.perform(get("/category/all").with(signedIn()))
                .andExpect(content().json("""
                        {"code":200,"message":"전체 카테고리 조회 성공","data":{
                          "toastNumberInEntire":12,"categories":[{"categoryId":5,"categoryTitle":"개발","toastNum":4}]}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void linksKeepNullFieldsBecauseOldAppRequiresTheKeys() throws Exception {
        given(legacyCategoryUseCase.links(USER_ID, 0L, Filter.UNREAD)).willReturn(new CategoryLinks(1,
                List.of(new LegacyToast(9L, "제목", "https://a.com", false, null, null))));

        mvc.perform(get("/category/0").param("filter", "UNREAD").with(signedIn()))
                .andExpect(content().json("""
                        {"code":200,"message":"세부 카테고리 조회 성공","data":{"allToastNum":1,"toastListDto":[
                          {"toastId":9,"toastTitle":"제목","linkUrl":"https://a.com","isRead":false,"categoryTitle":null,"thumbnailUrl":null}]}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void unknownFilterIs400() throws Exception {
        mvc.perform(get("/category/0").param("filter", "SOMETIMES").with(signedIn()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateCheckKeepsLegacyTypo() throws Exception {
        given(legacyCategoryUseCase.checkDuplicated(USER_ID, "개발")).willReturn(new Duplicated(true));

        mvc.perform(get("/category/check").param("title", "개발").with(signedIn()))
                .andExpect(content().json("""
                        {"code":200,"message":"중복 여부 체크 성공","data":{"isDupicated":true}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void moveAndRename() throws Exception {
        mvc.perform(patch("/category/priority").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"categoryId\":5,\"newPriority\":2}"))
                .andExpect(status().isOk());
        mvc.perform(patch("/category/title").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"categoryId\":5,\"newTitle\":\"읽을거리\"}"))
                .andExpect(status().isOk());
        then(legacyCategoryUseCase).should().move(USER_ID, 5L, 2);
        then(legacyCategoryUseCase).should().rename(USER_ID, 5L, "읽을거리");
    }
}
