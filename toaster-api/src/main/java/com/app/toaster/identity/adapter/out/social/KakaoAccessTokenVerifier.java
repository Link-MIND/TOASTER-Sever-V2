package com.app.toaster.identity.adapter.out.social;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Kakao access token 으로 사용자 정보를 조회해 신원을 확인한다.
 * 웹은 인가 코드를 받으므로 먼저 {@link #exchange} 로 access token 을 얻는다.
 */
@Component
class KakaoAccessTokenVerifier {

    static final String API_BASE_URL = "https://kapi.kakao.com";
    static final String AUTH_BASE_URL = "https://kauth.kakao.com";

    private final RestClient restClient;
    private final KakaoProperties properties;

    KakaoAccessTokenVerifier(RestClient.Builder builder, KakaoProperties properties) {
        this.restClient = builder.build();
        this.properties = properties;
    }

    SocialIdentity verify(String accessToken) {
        try {
            if (properties.appId() != null) {
                verifyIssuedToOurApp(accessToken);
            }
            KakaoUser user = restClient.get()
                    .uri(API_BASE_URL + "/v2/user/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
                    })
                    .body(KakaoUser.class);
            if (user == null || user.id() == null) {
                throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
            }
            String nickname = user.properties() == null ? null : user.properties().nickname();
            return new SocialIdentity(SocialProvider.KAKAO, String.valueOf(user.id()), nickname);
        } catch (RestClientException e) {
            throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
        }
    }

    /**
     * 다른 카카오 앱에서 발급된 토큰을 거부한다. 회원번호는 앱마다 달라서 남의 앱 토큰으로 우리 사용자가 되지는 않지만,
     * 우리 앱의 토큰만 받는 게 정석이다.
     */
    private void verifyIssuedToOurApp(String accessToken) {
        KakaoTokenInfo info = restClient.get()
                .uri(API_BASE_URL + "/v1/user/access_token_info")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
                })
                .body(KakaoTokenInfo.class);
        if (info == null || !properties.appId().equals(info.appId())) {
            throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
        }
    }

    /**
     * 인가 코드 → access token. redirect_uri 는 허용 목록에 있어야 한다 (코드 탈취 후 다른 곳으로 돌리는 것 방지).
     */
    String exchange(String code, String redirectUri) {
        if (properties.restApiKey() == null || !properties.redirectUris().contains(redirectUri)) {
            throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
        }
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", properties.restApiKey());
        form.add("redirect_uri", redirectUri);
        form.add("code", code);
        if (properties.clientSecret() != null && !properties.clientSecret().isBlank()) {
            form.add("client_secret", properties.clientSecret());
        }
        try {
            KakaoToken token = restClient.post()
                    .uri(AUTH_BASE_URL + "/oauth/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
                    })
                    .body(KakaoToken.class);
            if (token == null || token.accessToken() == null) {
                throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
            }
            return token.accessToken();
        } catch (RestClientException e) {
            throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
        }
    }

    record KakaoUser(Long id, Properties properties) {

        record Properties(String nickname) {
        }
    }

    record KakaoToken(@JsonProperty("access_token") String accessToken) {
    }

    record KakaoTokenInfo(Long id, @JsonProperty("app_id") Long appId) {
    }
}
