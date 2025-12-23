package com.app.toaster.legacy.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.legacy.application.port.in.LegacyUserUseCase;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.LegacyCategory;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.MainPage;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.MyPage;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.PushAllowed;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.Settings;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(LegacyUserController.class)
class LegacyUserControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LegacyUserUseCase legacyUserUseCase;

    @Test
    void mainPageMatchesOldAndroidDto() throws Exception {
        given(legacyUserUseCase.mainPage(USER_ID)).willReturn(
                new MainPage("수현", 3, 10, List.of(new LegacyCategory(5L, "개발", 4))));

        mvc.perform(get("/user/main").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"code":200,"message":"메인 페이지 유저 정보 조회 성공","data":{
                          "nickname":"수현","readToastNum":3,"allToastNum":10,
                          "mainCategoryListDto":[{"categoryId":5,"categoryTitle":"개발","toastNum":4}]}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void myPageMatchesOldAndroidDto() throws Exception {
        given(legacyUserUseCase.myPage(USER_ID)).willReturn(new MyPage("수현", "", 6, 2, 3));

        mvc.perform(get("/user/my-page").with(signedIn()))
                .andExpect(content().json("""
                        {"code":200,"message":"마이 페이지 조회 성공","data":{
                          "nickname":"수현","profile":"","allReadToast":6,"thisWeekendRead":2,"thisWeekendSaved":3}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void settingsAndPushToggle() throws Exception {
        given(legacyUserUseCase.settings(USER_ID)).willReturn(new Settings("수현", false));
        given(legacyUserUseCase.changePushAllowed(USER_ID, true)).willReturn(new PushAllowed(true));

        mvc.perform(get("/user/settings").with(signedIn()))
                .andExpect(content().json("""
                        {"code":200,"message":"설정 페이지 조회 성공","data":{"nickname":"수현","fcmIsAllowed":false}}
                        """, JsonCompareMode.STRICT));
        mvc.perform(patch("/user/notification").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"allowedPush\":true}"))
                .andExpect(content().json("""
                        {"code":200,"message":"푸시알림 수정 성공","data":{"isAllowed":true}}
                        """, JsonCompareMode.STRICT));
    }
}
