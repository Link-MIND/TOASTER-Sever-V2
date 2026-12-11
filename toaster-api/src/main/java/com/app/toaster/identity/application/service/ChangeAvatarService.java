package com.app.toaster.identity.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.ChangeAvatarUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.application.port.out.SocialAccountPort;
import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.domain.Avatar;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ChangeAvatarService implements ChangeAvatarUseCase {

    private final UserPort userPort;
    private final SocialAccountPort socialAccountPort;
    private final ProfileAssembler assembler;

    ChangeAvatarService(UserPort userPort, SocialAccountPort socialAccountPort, ProfileAssembler assembler) {
        this.userPort = userPort;
        this.socialAccountPort = socialAccountPort;
        this.assembler = assembler;
    }

    @Override
    @Transactional
    public MyProfile changeAvatar(long userId, String avatarKey) {
        Avatar avatar = avatarKey == null ? null
                : Avatar.fromKey(avatarKey).orElseThrow(() -> new BusinessException(IdentityErrorCode.INVALID_AVATAR));
        User user = userPort.findById(userId)
                .orElseThrow(() -> new BusinessException(IdentityErrorCode.USER_NOT_FOUND));
        User changed = userPort.save(user.withAvatar(avatar));
        return assembler.profile(changed, socialAccountPort.findAllByUserId(userId).stream().map(SocialAccount::provider).toList());
    }
}
