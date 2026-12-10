package com.app.toaster.legacy.adapter.in.web;

import static com.app.toaster.support.AuthRequests.DEVICE_ID;
import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase;
import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase.SignIn;
import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase.TokenHealth;
import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase.Tokens;
import com.app.toaster.support.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 응답은 구 Android 앱의 DTO 와 필드가 정확히 같아야 한다 (모르는 필드가 있어도 파싱이 실패한다). 그래서 STRICT 로 비교한다.
 */
@ControllerTest(LegacyAuthController.class)
class LegacyAuthControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LegacyAuthUseCase legacyAuthUseCase;

    @Test
    void signInTakesSocialTokenFromAuthorizationHeaderWithoutBearer() throws Exception {
        given(legacyAuthUseCase.signIn("kakao-token", "KAKAO", "fcm-1"))
                .willReturn(new SignIn(7L, "access", "refresh", "fcm-1", true, false, ""));

        mvc.perform(post("/auth").header("Authorization", "kakao-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"socialType\":\"KAKAO\",\"fcmToken\":\"fcm-1\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"code":200,"message":"로그인 성공","data":{
                          "userId":7,"accessToken":"access","refreshToken":"refresh","fcmToken":"fcm-1",
                          "isRegistered":true,"fcmIsAllowed":false,"profile":""}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void reissueTakesRefreshTokenHeader() throws Exception {
        given(legacyAuthUseCase.reissue("old-refresh")).willReturn(new Tokens("new-access", "new-refresh"));

        mvc.perform(post("/auth/token").header("refreshToken", "old-refresh"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"code":200,"message":"토큰 재발급 성공","data":{"accessToken":"new-access","refreshToken":"new-refresh"}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void tokenHealthReadsTokenHeaderWithoutAuthentication() throws Exception {
        given(legacyAuthUseCase.checkTokenHealth("v2-access")).willReturn(new TokenHealth(true));

        // 구 iOS 공유 확장은 accessToken 이 아니라 token 헤더에 담는다
        mvc.perform(post("/auth/token/health").header("token", "v2-access"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"code":200,"message":"토큰 헬스체크 성공","data":{"tokenHealth":true}}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void tokenHealthIsUnauthorizedWhenTokenIsNotUsable() throws Exception {
        given(legacyAuthUseCase.checkTokenHealth("expired"))
                .willThrow(new BusinessException(CommonErrorCode.UNAUTHORIZED));

        mvc.perform(post("/auth/token/health").header("token", "expired"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signOutEndsThisDeviceSession() throws Exception {
        mvc.perform(post("/auth/sign-out").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"code\":200,\"message\":\"로그아웃 성공\",\"data\":null}", JsonCompareMode.STRICT));
        then(legacyAuthUseCase).should().signOut(USER_ID, DEVICE_ID);
    }

    @Test
    void withdraw() throws Exception {
        mvc.perform(delete("/auth/withdraw").with(signedIn()))
                .andExpect(status().isOk());
        then(legacyAuthUseCase).should().withdraw(USER_ID);
    }

    @Test
    void signOutRequiresToken() throws Exception {
        mvc.perform(post("/auth/sign-out"))
                .andExpect(status().isUnauthorized());
    }
}
