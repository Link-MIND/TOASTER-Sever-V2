package com.app.toaster.identity.application.port.in;

import com.app.toaster.identity.domain.SocialProvider;
import java.util.List;

public record MyProfile(long userId, String nickname, String profileImageUrl, List<SocialProvider> providers) {
}
