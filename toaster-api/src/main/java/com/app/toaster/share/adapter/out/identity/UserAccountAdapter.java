package com.app.toaster.share.adapter.out.identity;

import com.app.toaster.identity.UserProfileApi;
import com.app.toaster.share.application.port.out.UserAccountPort;
import org.springframework.stereotype.Component;

@Component
class UserAccountAdapter implements UserAccountPort {

    private final UserProfileApi userProfileApi;

    UserAccountAdapter(UserProfileApi userProfileApi) {
        this.userProfileApi = userProfileApi;
    }

    @Override
    public boolean isGuest(long userId) {
        return userProfileApi.isGuest(userId);
    }
}
