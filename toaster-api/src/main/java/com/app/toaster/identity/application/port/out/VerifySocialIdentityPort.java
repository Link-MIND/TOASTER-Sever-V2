package com.app.toaster.identity.application.port.out;

import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;

public interface VerifySocialIdentityPort {

    /**
     * @throws com.app.toaster.common.error.BusinessException 토큰이 유효하지 않으면 INVALID_SOCIAL_TOKEN
     */
    SocialIdentity verify(SocialProvider provider, SocialCredential credential);
}
