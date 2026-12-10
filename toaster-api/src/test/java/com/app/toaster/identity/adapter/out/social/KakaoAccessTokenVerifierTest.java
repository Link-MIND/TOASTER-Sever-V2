package com.app.toaster.identity.adapter.out.social;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class KakaoAccessTokenVerifierTest {

    private static final String REDIRECT = "https://toaster.test/auth/kakao/callback";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer kakao = MockRestServiceServer.bindTo(builder).build();
    private final KakaoAccessTokenVerifier verifier =
            new KakaoAccessTokenVerifier(builder, new KakaoProperties("rest-key", "secret", List.of(REDIRECT), null, null));

    @Test
    void exchangesCodeThenReadsUser() {
        kakao.expect(requestTo(KakaoAccessTokenVerifier.AUTH_BASE_URL + "/oauth/token"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().formDataContains(java.util.Map.of(
                        "grant_type", "authorization_code", "client_id", "rest-key", "client_secret", "secret",
                        "redirect_uri", REDIRECT, "code", "the-code")))
                .andRespond(withSuccess("{\"access_token\":\"kakao-access\",\"token_type\":\"bearer\"}",
                        MediaType.APPLICATION_JSON));
        kakao.expect(requestTo(KakaoAccessTokenVerifier.API_BASE_URL + "/v2/user/me"))
                .andExpect(header("Authorization", "Bearer kakao-access"))
                .andRespond(withSuccess("{\"id\":12345,\"properties\":{\"nickname\":\"도리\"}}", MediaType.APPLICATION_JSON));

        SocialIdentity identity = verifier.verify(verifier.exchange("the-code", REDIRECT));

        assertThat(identity).isEqualTo(new SocialIdentity(SocialProvider.KAKAO, "12345", "도리"));
        kakao.verify();
    }

    @Test
    void acceptsTokenIssuedToOurApp() {
        KakaoAccessTokenVerifier checking = checkingAppId(1234L);
        kakao.expect(requestTo(KakaoAccessTokenVerifier.API_BASE_URL + "/v1/user/access_token_info"))
                .andExpect(header("Authorization", "Bearer kakao-access"))
                .andRespond(withSuccess("{\"id\":12345,\"expires_in\":7199,\"app_id\":1234}", MediaType.APPLICATION_JSON));
        kakao.expect(requestTo(KakaoAccessTokenVerifier.API_BASE_URL + "/v2/user/me"))
                .andRespond(withSuccess("{\"id\":12345}", MediaType.APPLICATION_JSON));

        assertThat(checking.verify("kakao-access").subject()).isEqualTo("12345");
        kakao.verify();
    }

    @Test
    void rejectsTokenIssuedToAnotherApp() {
        KakaoAccessTokenVerifier checking = checkingAppId(1234L);
        kakao.expect(requestTo(KakaoAccessTokenVerifier.API_BASE_URL + "/v1/user/access_token_info"))
                .andRespond(withSuccess("{\"id\":12345,\"expires_in\":7199,\"app_id\":9999}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> checking.verify("other-app-token")).isInstanceOf(BusinessException.class);
        kakao.verify();   // 사용자 정보는 조회하지 않는다
    }

    private KakaoAccessTokenVerifier checkingAppId(long appId) {
        return new KakaoAccessTokenVerifier(builder, new KakaoProperties("rest-key", null, List.of(REDIRECT), null, appId));
    }

    @Test
    void rejectsRedirectUriNotInAllowList() {
        assertThatThrownBy(() -> verifier.exchange("the-code", "https://evil.example/cb"))
                .isInstanceOf(BusinessException.class);
        kakao.verify();
    }

    @Test
    void invalidCodeIsInvalidSocialToken() {
        kakao.expect(requestTo(KakaoAccessTokenVerifier.AUTH_BASE_URL + "/oauth/token"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThatThrownBy(() -> verifier.exchange("bad", REDIRECT)).isInstanceOf(BusinessException.class);
    }
}
