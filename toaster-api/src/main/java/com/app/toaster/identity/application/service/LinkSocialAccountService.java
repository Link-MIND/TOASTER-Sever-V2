package com.app.toaster.identity.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.LinkSocialAccountUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.application.port.out.SocialAccountPort;
import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.application.port.out.VerifySocialIdentityPort;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.identity.domain.User;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class LinkSocialAccountService implements LinkSocialAccountUseCase {

    private final VerifySocialIdentityPort verifySocialIdentityPort;
    private final UserPort userPort;
    private final SocialAccountPort socialAccountPort;
    private final ProfileAssembler assembler;
    private final Clock clock;

    LinkSocialAccountService(VerifySocialIdentityPort verifySocialIdentityPort, UserPort userPort,
                             SocialAccountPort socialAccountPort, ProfileAssembler assembler, Clock clock) {
        this.verifySocialIdentityPort = verifySocialIdentityPort;
        this.userPort = userPort;
        this.socialAccountPort = socialAccountPort;
        this.assembler = assembler;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MyProfile link(long userId, SocialProvider provider, SocialCredential credential) {
        User user = userPort.findById(userId)
                .orElseThrow(() -> new BusinessException(IdentityErrorCode.USER_NOT_FOUND));
        SocialIdentity identity = verifySocialIdentityPort.verify(provider, credential);
        List<SocialAccount> linked = socialAccountPort.findAllByUserId(userId);

        var owner = socialAccountPort.findByProviderAndSubject(identity.provider(), identity.subject());
        if (owner.isPresent()) {
            if (owner.get().userId() != userId) {
                throw new BusinessException(IdentityErrorCode.SOCIAL_ACCOUNT_IN_USE);
            }
            return profile(user, linked);
        }
        if (linked.stream().anyMatch(account -> account.provider() == identity.provider())) {
            throw new BusinessException(IdentityErrorCode.PROVIDER_ALREADY_LINKED);
        }

        SocialAccount added = socialAccountPort.save(SocialAccount.link(userId, identity, clock.instant()));
        // 게스트로 시작해 닉네임을 직접 바꾸지 않았을 때만 소셜 닉네임으로 (마이페이지에서 정한 이름은 지키기)
        if (linked.isEmpty() && user.hasGuestNickname()) {
            user = userPort.save(user.renamedTo(identity.nickname()));
        }
        return profile(user, append(linked, added));
    }

    private static List<SocialAccount> append(List<SocialAccount> linked, SocialAccount added) {
        var all = new ArrayList<>(linked);
        all.add(added);
        return all;
    }

    private MyProfile profile(User user, List<SocialAccount> accounts) {
        return assembler.profile(user, accounts.stream().map(SocialAccount::provider).toList());
    }
}
