package com.app.toaster.identity.application.port.in;

import com.app.toaster.identity.domain.Platform;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;

public record SignInCommand(
        SocialProvider provider,
        SocialCredential credential,
        String deviceKey,
        Platform platform,
        String pushToken
) {
}
