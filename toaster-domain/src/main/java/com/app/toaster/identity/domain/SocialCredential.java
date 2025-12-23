package com.app.toaster.identity.domain;

/**
 * 소셜 로그인 자격 증명.
 * 앱은 SDK 가 준 토큰(Kakao access token / Apple identity token)을, 웹은 Kakao 인가 코드를 보낸다.
 */
public sealed interface SocialCredential {

    record Token(String value) implements SocialCredential {
    }

    /**
     * @param redirectUri 인가 요청 때 쓴 redirect_uri. 토큰 교환 때 똑같이 보내야 한다.
     */
    record AuthorizationCode(String code, String redirectUri) implements SocialCredential {
    }
}
