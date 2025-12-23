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

import com.app.toaster.legacy.application.port.in.LegacyToast;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase.ModifiedCategory;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase.ModifiedTitle;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase.ReadStatus;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(LegacyToastController.class)
class LegacyToastControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LegacyToastUseCase legacyToastUseCase;

    @Test
    void saveReturns201() throws Exception {
        mvc.perform(post("/toast/save").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"linkUrl\":\"https://a.com\",\"categoryId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(content().json("{\"code\":201,\"message\":\"토스트 저장이 완료 되었습니다.\",\"data\":null}",
                        JsonCompareMode.STRICT));
        then(legacyToastUseCase).should().save(USER_ID, "https://a.com", 3L);
    }

    @Test
    void readTitleAndMove() throws Exception {
        given(legacyToastUseCase.changeReadStatus(USER_ID, 9L, true)).willReturn(new ReadStatus(true));
        given(legacyToastUseCase.rename(USER_ID, 9L, "새 제목")).willReturn(new ModifiedTitle("새 제목"));
        given(legacyToastUseCase.move(USER_ID, 9L, 3L)).willReturn(new ModifiedCategory(3L));

        mvc.perform(patch("/toast/is-read").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"toastId\":9,\"isRead\":true}"))
                .andExpect(content().json("{\"code\":200,\"message\":\"열람여부 수정 완료\",\"data\":{\"isRead\":true}}",
                        JsonCompareMode.STRICT));
        mvc.perform(patch("/toast/title").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"toastId\":9,\"title\":\"새 제목\"}"))
                .andExpect(content().json("{\"code\":200,\"message\":\"토스트 제목 수정 성공\",\"data\":{\"updatedTitle\":\"새 제목\"}}",
                        JsonCompareMode.STRICT));
        mvc.perform(patch("/toast/category").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"toastId\":9,\"categoryId\":3}"))
                .andExpect(content().json("{\"code\":200,\"message\":\"카테고리 이동 성공\",\"data\":{\"categoryId\":3}}",
                        JsonCompareMode.STRICT));
    }

    @Test
    void deleteTakesToastIdFromQuery() throws Exception {
        mvc.perform(delete("/toast/delete").param("toastId", "9").with(signedIn()))
                .andExpect(status().isOk());
        then(legacyToastUseCase).should().delete(USER_ID, 9L);
    }

    @Test
    void recentlySaved() throws Exception {
        given(legacyToastUseCase.recentlySaved(USER_ID)).willReturn(
                List.of(new LegacyToast(9L, "제목", "https://a.com", true, "개발", "https://img/a.png")));

        mvc.perform(get("/toast/recent-saved").with(signedIn()))
                .andExpect(content().json("""
                        {"code":200,"message":"최근 저장한 토스트 조회 성공","data":[
                          {"toastId":9,"toastTitle":"제목","linkUrl":"https://a.com","isRead":true,
                           "categoryTitle":"개발","thumbnailUrl":"https://img/a.png"}]}
                        """, JsonCompareMode.STRICT));
    }
}
