package com.app.toaster.identity.adapter.out.social;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.out.VerifySocialIdentityPort;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialCredential.AuthorizationCode;
import com.app.toaster.identity.domain.SocialCredential.Token;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import org.springframework.stereotype.Component;

@Component
class SocialIdentityAdapter implements VerifySocialIdentityPort {

    private final KakaoAccessTokenVerifier kakao;
    private final AppleIdentityTokenVerifier apple;

    SocialIdentityAdapter(KakaoAccessTokenVerifier kakao, AppleIdentityTokenVerifier apple) {
        this.kakao = kakao;
        this.apple = apple;
    }

    @Override
    public SocialIdentity verify(SocialProvider provider, SocialCredential credential) {
        return switch (credential) {
            case Token(String value) -> switch (provider) {
                case KAKAO -> kakao.verify(value);
                case APPLE -> apple.verify(value);
            };
            case AuthorizationCode(String code, String redirectUri) -> switch (provider) {
                case KAKAO -> kakao.verify(kakao.exchange(code, redirectUri));
                // Sign in with Apple JS 는 popup 모드에서 id_token 을 바로 주므로 코드 교환을 쓰지 않는다
                case APPLE -> throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
            };
        };
    }
}
