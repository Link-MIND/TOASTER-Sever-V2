package com.app.toaster.identity.application.service;

import com.app.toaster.identity.UserProfileApi;
import com.app.toaster.identity.application.port.out.SocialAccountPort;
import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.domain.User;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class UserProfileApiService implements UserProfileApi {

    private final UserPort userPort;
    private final SocialAccountPort socialAccountPort;

    UserProfileApiService(UserPort userPort, SocialAccountPort socialAccountPort) {
        this.userPort = userPort;
        this.socialAccountPort = socialAccountPort;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isGuest(long userId) {
        return socialAccountPort.findAllByUserId(userId).isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, String> findNicknames(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return userPort.findAllByIds(userIds).stream().collect(Collectors.toMap(User::id, User::nickname));
    }
}
