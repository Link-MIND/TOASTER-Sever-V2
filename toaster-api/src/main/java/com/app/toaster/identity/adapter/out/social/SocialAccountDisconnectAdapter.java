package com.app.toaster.identity.adapter.out.social;

import com.app.toaster.identity.application.port.out.DisconnectSocialAccountPort;
import com.app.toaster.identity.domain.SocialProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
class SocialAccountDisconnectAdapter implements DisconnectSocialAccountPort {

    private static final Logger log = LoggerFactory.getLogger(SocialAccountDisconnectAdapter.class);

    private final KakaoAccountUnlinker kakao;

    SocialAccountDisconnectAdapter(KakaoAccountUnlinker kakao) {
        this.kakao = kakao;
    }

    @Override
    public void disconnect(SocialProvider provider, String subject) {
        switch (provider) {
            case KAKAO -> kakao.unlink(subject);
            // Apple revoke 는 Apple refresh token(인가 코드 교환으로 받음)이 있어야 한다. 아직 받지 않으므로 하지 않는다.
            case APPLE -> log.info("Apple token revocation is not implemented yet; skipping");
        }
    }
}
