package com.app.toaster.identity.adapter.out.social;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * 카카오 "연결 끊기". 사용자 토큰 없이 Admin 키로 회원번호를 지정해 끊는다 (탈퇴 시점엔 사용자 토큰이 없다).
 * Admin 키가 없으면 아무것도 하지 않는다 (로컬·테스트).
 */
@Component
class KakaoAccountUnlinker {

    private static final Logger log = LoggerFactory.getLogger(KakaoAccountUnlinker.class);

    /** 이미 연결이 끊긴(또는 없는) 사용자 */
    private static final String NOT_REGISTERED_USER = "-101";

    private final RestClient restClient;
    private final KakaoProperties properties;

    KakaoAccountUnlinker(RestClient.Builder builder, KakaoProperties properties) {
        this.restClient = builder.build();
        this.properties = properties;
    }

    void unlink(String subject) {
        if (properties.adminKey() == null || properties.adminKey().isBlank()) {
            log.info("Kakao admin key is not configured; skipping unlink");
            return;
        }
        var form = new LinkedMultiValueMap<String, String>();
        form.add("target_id_type", "user_id");
        form.add("target_id", subject);
        try {
            restClient.post()
                    .uri(KakaoAccessTokenVerifier.API_BASE_URL + "/v1/user/unlink")
                    .header(HttpHeaders.AUTHORIZATION, "KakaoAK " + properties.adminKey())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST && e.getResponseBodyAsString().contains(NOT_REGISTERED_USER)) {
                return;   // 사용자가 카카오 쪽에서 먼저 끊었다
            }
            throw e;
        }
    }
}
