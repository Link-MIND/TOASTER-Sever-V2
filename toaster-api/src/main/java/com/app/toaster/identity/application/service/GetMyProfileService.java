package com.app.toaster.identity.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.GetMyProfileUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.application.port.out.SocialAccountPort;
import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetMyProfileService implements GetMyProfileUseCase {

    private final UserPort userPort;
    private final SocialAccountPort socialAccountPort;

    GetMyProfileService(UserPort userPort, SocialAccountPort socialAccountPort) {
        this.userPort = userPort;
        this.socialAccountPort = socialAccountPort;
    }

    @Override
    @Transactional(readOnly = true)
    public MyProfile getMyProfile(long userId) {
        User user = userPort.findById(userId)
                .orElseThrow(() -> new BusinessException(IdentityErrorCode.USER_NOT_FOUND));
        var providers = socialAccountPort.findAllByUserId(userId).stream()
                .map(SocialAccount::provider)
                .toList();
        return new MyProfile(user.id(), user.nickname(), user.profileImageUrl(), providers);
    }
}
