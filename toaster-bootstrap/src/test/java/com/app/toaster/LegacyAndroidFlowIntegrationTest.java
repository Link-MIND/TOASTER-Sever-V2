package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.crypto.Sha256;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * 업데이트할 수 없는 구 Android 앱 시나리오. 구 앱은 옛 경로·옛 헤더(accessToken / refreshToken)·옛 응답 모양을 쓴다.
 */
class LegacyAndroidFlowIntegrationTest extends IntegrationTestSupport {

    /** src/test/resources/application.yml 의 toaster.legacy.android-jwt-secret */
    private static final String LEGACY_SECRET = "legacy-android-test-secret-0123456789-abcdefghij";

    @Test
    void oldAndroidTokenIsExchangedOnceWithoutRelogin() throws Exception {
        long userId = migratedAndroidUser("legacy-1", 777L);
        String legacyAccess = legacyJwt(777L, Duration.ofDays(7));
        String legacyRefresh = legacyJwt(777L, Duration.ofDays(14));
        storeLegacyRefreshToken(777L, legacyRefresh);

        // 구 앱이 들고 있던 access token 은 v2 에서 401 → 구 앱이 refresh token 으로 재발급을 시도한다
        legacy(get("/user/main"), legacyAccess).andExpect(status().isUnauthorized());
        String exchanged = legacy(post("/auth/token").header("refreshToken", legacyRefresh), null)
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String access = JsonPath.read(exchanged, "$.data.accessToken");
        String refresh = JsonPath.read(exchanged, "$.data.refreshToken");

        // 구 앱은 401 마다 따로 재발급한다: 같은 토큰으로 바로 다시 와도 같은 결과
        String again = legacy(post("/auth/token").header("refreshToken", legacyRefresh), null)
                .andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<String>read(again, "$.data.refreshToken")).isEqualTo(refresh);
        // 잠시 뒤엔 같은 레거시 토큰을 다시 쓸 수 없다
        clock.advance(Duration.ofSeconds(31));
        legacy(post("/auth/token").header("refreshToken", legacyRefresh), null).andExpect(status().isUnauthorized());

        // 받은 v2 토큰을 accessToken 헤더에 실어 그대로 쓴다
        String main = legacy(get("/user/main"), access).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<String>read(main, "$.data.nickname")).isEqualTo("닉네임");

        // 구 앱에서 저장한 링크가 v2(iOS·웹)에도 바로 보인다
        legacy(post("/toast/save").contentType(MediaType.APPLICATION_JSON)
                .content("{\"linkUrl\":\"https://android.example.com/a\",\"categoryId\":null}"), access)
                .andExpect(status().isCreated());
        String v2Links = perform(get("/api/v1/links"), access, null);
        assertThat(JsonPath.<List<String>>read(v2Links, "$.items[*].url")).containsExactly("https://android.example.com/a");
        assertThat(JsonPath.<Integer>read(perform(get("/api/v1/users/me"), access, null), "$.userId"))
                .isEqualTo((int) userId);

        // 그 다음부터는 v2 refresh token 으로 재발급
        String reissued = legacy(post("/auth/token").header("refreshToken", refresh), null)
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<String>read(reissued, "$.data.refreshToken")).isNotEqualTo(refresh);
    }

    @Test
    void legacyRefreshTokenThatWasNotTheLastOneIssuedIsRejected() throws Exception {
        migratedAndroidUser("legacy-2", 778L);
        storeLegacyRefreshToken(778L, legacyJwt(778L, Duration.ofDays(14)));
        String olderToken = legacyJwt(778L, Duration.ofDays(13));   // 로그아웃 등으로 이미 바뀐 토큰

        legacy(post("/auth/token").header("refreshToken", olderToken), null).andExpect(status().isUnauthorized());
        legacy(post("/auth/token").header("refreshToken", legacyJwt(778L, Duration.ofSeconds(-1))), null)
                .andExpect(status().isUnauthorized());   // 만료
    }

    @Test
    void kakaoSignInFromOldApp() throws Exception {
        given(verifySocialIdentityPort.verify(eq(SocialProvider.KAKAO), eq(new SocialCredential.Token("kakao-legacy-3"))))
                .willReturn(new SocialIdentity(SocialProvider.KAKAO, "legacy-3", "안드"));
        MockHttpServletRequestBuilder signIn = post("/auth").header("Authorization", "kakao-legacy-3")
                .contentType(MediaType.APPLICATION_JSON).content("{\"socialType\":\"KAKAO\",\"fcmToken\":\"fcm-xyz\"}");

        String first = legacy(signIn, null).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<Boolean>read(first, "$.data.isRegistered")).isFalse();
        assertThat(JsonPath.<String>read(first, "$.data.fcmToken")).isEqualTo("fcm-xyz");
        assertThat(JsonPath.<String>read(first, "$.data.profile")).isEmpty();

        String second = legacy(post("/auth").header("Authorization", "kakao-legacy-3")
                .contentType(MediaType.APPLICATION_JSON).content("{\"socialType\":\"KAKAO\",\"fcmToken\":\"fcm-xyz\"}"), null)
                .andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<Boolean>read(second, "$.data.isRegistered")).isTrue();
        assertThat(JsonPath.<Integer>read(second, "$.data.userId")).isEqualTo(JsonPath.<Integer>read(first, "$.data.userId"));
    }

    @Test
    void clipsHomeSearchAndNotice() throws Exception {
        String token = access(signIn("legacy-4", "android", "ANDROID"));
        for (String title : List.of("개발", "여행", "맛집", "읽을거리")) {
            legacy(post("/category").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"categoryTitle\":\"" + title + "\"}"), token).andExpect(status().isCreated());
        }
        List<Integer> ids = JsonPath.read(body(get("/category/all"), token), "$.data.categories[*].categoryId");
        int dev = ids.get(0);
        int food = ids.get(2);

        // 화면 위치는 1부터: 맛집을 맨 위로
        legacy(patch("/category/priority").contentType(MediaType.APPLICATION_JSON)
                .content("{\"categoryId\":" + food + ",\"newPriority\":1}"), token).andExpect(status().isOk());
        assertThat(JsonPath.<List<String>>read(body(get("/category/all"), token), "$.data.categories[*].categoryTitle"))
                .containsExactly("맛집", "개발", "여행", "읽을거리");
        assertThat(JsonPath.<Boolean>read(body(get("/category/check").param("title", "개발"), token), "$.data.isDupicated"))
                .isTrue();

        legacy(post("/toast/save").contentType(MediaType.APPLICATION_JSON)
                .content("{\"linkUrl\":\"https://ddd.example.com\",\"categoryId\":" + dev + "}"), token)
                .andExpect(status().isCreated());
        // 클립을 열면 "최근 열어본 순" 에 반영되고, 클립이 4개 이상이면 홈에는 최근 연 3개만
        String detail = body(get("/category/" + dev).param("filter", "UNREAD"), token);
        assertThat(JsonPath.<Integer>read(detail, "$.data.allToastNum")).isEqualTo(1);
        assertThat(JsonPath.<String>read(detail, "$.data.toastListDto[0].categoryTitle")).isEqualTo("개발");
        String main = body(get("/user/main"), token);
        assertThat(JsonPath.<List<Object>>read(main, "$.data.mainCategoryListDto")).hasSize(3);
        assertThat(JsonPath.<String>read(main, "$.data.mainCategoryListDto[0].categoryTitle")).isEqualTo("개발");

        // 검색: 링크 URL 과 클립 제목을 함께, 없으면 code 204
        String found = body(get("/main/search").param("query", "ddd"), token);
        assertThat(JsonPath.<List<String>>read(found, "$.data.toasts[*].linkUrl")).containsExactly("https://ddd.example.com");
        assertThat(JsonPath.<Integer>read(body(get("/main/search").param("query", "없는말"), token), "$.code")).isEqualTo(204);

        // 웹 이전 안내는 홈의 "이주의 추천 사이트"·"이주의 링크" 카드로. 문구가 앱에 박힌 설문 팝업은 쓰지 않는다
        assertThat(JsonPath.<List<String>>read(body(get("/sites"), token), "$.data[*].siteUrl"))
                .containsExactly("https://toaster.test/moved");
        assertThat(JsonPath.<List<String>>read(body(get("/toast/week"), token), "$.data[*].linkTitle"))
                .containsExactly("토스터가 웹으로 이사했어요");
        assertThat(JsonPath.<List<Object>>read(body(get("/api/v2/popup"), token), "$.data.popupList")).isEmpty();
    }

    @Test
    void withdrawFromOldAppForgetsLegacyMapping() throws Exception {
        long userId = migratedAndroidUser("legacy-5", 779L);
        String token = access(signIn("legacy-5", "android", "ANDROID"));

        legacy(delete("/auth/withdraw"), token).andExpect(status().isOk());

        assertThat(count("SELECT count(*) FROM legacy_user_map WHERE user_id = ?", userId)).isZero();
    }

    // ---------- helpers ----------

    /** 이관으로 들어온 Android 사용자: v2 사용자 + legacy_user_map(ANDROID, legacyId) */
    private long migratedAndroidUser(String subject, long legacyId) throws Exception {
        String token = access(signIn(subject, "ios", "IOS"));
        long userId = ((Number) JsonPath.read(perform(get("/api/v1/users/me"), token, null), "$.userId")).longValue();
        jdbc.sql("INSERT INTO legacy_user_map (source, legacy_user_id, user_id) VALUES ('ANDROID', ?, ?)")
                .params(legacyId, userId).update();
        return userId;
    }

    private void storeLegacyRefreshToken(long legacyId, String refreshToken) {
        jdbc.sql("UPDATE legacy_user_map SET legacy_refresh_token_hash = ? WHERE source = 'ANDROID' AND legacy_user_id = ?")
                .params(Sha256.hex(refreshToken), legacyId).update();
    }

    /** 레거시 JwtService 와 같은 방식: 키 = Base64(secret) 의 UTF-8 바이트, userId 는 문자열 클레임 */
    private String legacyJwt(long legacyUserId, Duration ttl) throws Exception {
        byte[] key = Base64.getEncoder().encodeToString(LEGACY_SECRET.getBytes(StandardCharsets.UTF_8))
                .getBytes(StandardCharsets.UTF_8);
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("token")
                .issueTime(Date.from(clock.instant()))
                .expirationTime(Date.from(clock.instant().plus(ttl)))
                .claim("userId", String.valueOf(legacyUserId))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS512), claims);
        jwt.sign(new MACSigner(key));
        return jwt.serialize();
    }

    /** 구 앱처럼 토큰을 accessToken 헤더에 싣는다 */
    private org.springframework.test.web.servlet.ResultActions legacy(MockHttpServletRequestBuilder request, String token)
            throws Exception {
        if (token != null) {
            request.header("accessToken", token);
        }
        return mvc.perform(request);
    }

    private String body(MockHttpServletRequestBuilder request, String token) throws Exception {
        return legacy(request, token).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }
}
