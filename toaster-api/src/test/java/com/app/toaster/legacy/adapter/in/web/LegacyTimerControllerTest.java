package com.app.toaster.legacy.adapter.in.web;

import static com.app.toaster.support.AuthRequests.signedIn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.support.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@ControllerTest(LegacyTimerController.class)
class LegacyTimerControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void timerTabShowsEmptyListsWithOldAndroidDtoFields() throws Exception {
        mvc.perform(get("/timer/main").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"code":200,"message":"타이머 페이지 조회 성공","data":{"completedTimerList":[],"waitingTimerList":[]}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void creatingOrChangingTimersIsGone() throws Exception {
        String body = "{\"categoryId\":1,\"remindTime\":\"09:00\",\"remindDates\":[1,2]}";
        for (MockHttpServletRequestBuilder request : new MockHttpServletRequestBuilder[]{
                post("/timer").contentType(MediaType.APPLICATION_JSON).content(body),
                patch("/timer/datetime/3").contentType(MediaType.APPLICATION_JSON).content(body),
                patch("/timer/alarm/3"),
                delete("/timer/3")}) {
            mvc.perform(request.with(signedIn()))
                    .andExpect(status().isGone())
                    .andExpect(content().json("""
                            {"code":410,"message":"리마인드 타이머는 종료된 기능입니다.","data":null}
                            """, JsonCompareMode.STRICT));
        }
    }
}
