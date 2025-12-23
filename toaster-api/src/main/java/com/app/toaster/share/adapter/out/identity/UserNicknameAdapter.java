package com.app.toaster.share.adapter.out.identity;

import com.app.toaster.identity.UserProfileApi;
import com.app.toaster.share.application.port.out.UserNicknamePort;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class UserNicknameAdapter implements UserNicknamePort {

    private final UserProfileApi userProfileApi;

    UserNicknameAdapter(UserProfileApi userProfileApi) {
        this.userProfileApi = userProfileApi;
    }

    @Override
    public Map<Long, String> findNicknames(Set<Long> userIds) {
        return userProfileApi.findNicknames(userIds);
    }
}
