package com.app.toaster.identity.adapter.out.social;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 카카오 연동 설정. restApiKey·clientSecret·redirectUris 는 웹 로그인(인가 코드 교환)에만 쓴다.
 *
 * @param restApiKey   Kakao REST API 키 (client_id)
 * @param clientSecret 콘솔에서 Client Secret 을 켰을 때만 (비어 있으면 보내지 않음)
 * @param redirectUris 허용하는 redirect_uri. 콘솔에 등록한 값과 같아야 하고, 목록에 없으면 거부한다
 * @param adminKey     Admin 키. 탈퇴 시 "연결 끊기"에 쓴다. 비어 있으면 끊지 않는다
 * @param appId        카카오 앱 ID (콘솔 > 앱 설정 > 앱 키 옆). 있으면 로그인 토큰이 이 앱에서 발급된 것인지 확인한다
 */
@ConfigurationProperties("toaster.social.kakao")
record KakaoProperties(String restApiKey, String clientSecret, List<String> redirectUris, String adminKey, Long appId) {

    KakaoProperties {
        redirectUris = redirectUris == null ? List.of() : List.copyOf(redirectUris);
    }
}
