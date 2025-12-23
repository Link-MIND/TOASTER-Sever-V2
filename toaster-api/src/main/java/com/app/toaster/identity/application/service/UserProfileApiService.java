package com.app.toaster.identity.application.service;

import com.app.toaster.identity.UserProfileApi;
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

    UserProfileApiService(UserPort userPort) {
        this.userPort = userPort;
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
