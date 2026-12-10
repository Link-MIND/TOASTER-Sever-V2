package com.app.toaster.legacy.adapter.in.web;

import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase;
import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.Hidden;
import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.Popups;
import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.RecommendSite;
import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.WeekLink;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(LegacyNoticeController.class)
class LegacyNoticeControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LegacyNoticeUseCase legacyNoticeUseCase;

    @Test
    void recommendSiteCardMatchesOldAndroidDto() throws Exception {
        given(legacyNoticeUseCase.recommendSites()).willReturn(List.of(
                new RecommendSite(2L, "사이트", "DEVELOP", "https://toaster.app/legacy/a.png", "https://example.com/")));

        mvc.perform(get("/sites").with(signedIn()))
                .andExpect(content().json("""
                        {"code":200,"message":"설정 페이지 조회 성공","data":[
                          {"siteId":2,"siteTitle":"사이트","siteSub":"DEVELOP",
                           "siteImg":"https://toaster.app/legacy/a.png","siteUrl":"https://example.com/"}]}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void weekLinkCardMatchesOldAndroidDto() throws Exception {
        given(legacyNoticeUseCase.weekLinks(false)).willReturn(List.of(
                new WeekLink(9001L, "토스터가 웹으로 이사했어요", null, "https://toaster.app/moved")));

        mvc.perform(get("/toast/week").with(signedIn()).header("User-Agent", "okhttp/4.12.0"))
                .andExpect(content().json("""
                        {"code":200,"message":"이주의 링크 조회 성공","data":[
                          {"linkId":9001,"linkTitle":"토스터가 웹으로 이사했어요","linkImg":null,"linkUrl":"https://toaster.app/moved"}]}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void oldIosAppIsRecognizedByUserAgent() throws Exception {
        given(legacyNoticeUseCase.weekLinks(true)).willReturn(List.of());

        mvc.perform(get("/toast/week").with(signedIn())
                        .header("User-Agent", "TOASTER-iOS/1.2.1 (TeamLinkMIND.TOASTER-iOS; build:1; iOS 18.6.0) Alamofire/5.10.2"))
                .andExpect(content().json("{\"code\":200,\"message\":\"이주의 링크 조회 성공\",\"data\":[]}", JsonCompareMode.STRICT));
        then(legacyNoticeUseCase).should().weekLinks(true);
    }

    @Test
    void popupIsAlwaysEmptyAndHideStillAnswers() throws Exception {
        given(legacyNoticeUseCase.popups()).willReturn(new Popups(List.of()));
        given(legacyNoticeUseCase.hide(9001L, 7L)).willReturn(new Hidden(9001L, "2026-11-06"));

        mvc.perform(get("/api/v2/popup").with(signedIn()))
                .andExpect(content().json("{\"code\":200,\"message\":\"팝업 정보 조회 성공\",\"data\":{\"popupList\":[]}}",
                        JsonCompareMode.STRICT));
        mvc.perform(patch("/api/v2/popup").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"popupId\":9001,\"hideDate\":7}"))
                .andExpect(content().json("""
                        {"code":200,"message":"팝업 데이터 수정 성공","data":{"popupId":9001,"hideUntil":"2026-11-06"}}
                        """, JsonCompareMode.STRICT));
    }
}
