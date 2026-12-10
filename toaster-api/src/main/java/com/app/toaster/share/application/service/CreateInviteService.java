package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.CreateInviteUseCase;
import com.app.toaster.share.application.port.out.InvitePort;
import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.MemberRole;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CreateInviteService implements CreateInviteUseCase {

    private final MemberAccess memberAccess;
    private final InvitePort invitePort;
    private final SpreadGuard spreadGuard;
    private final Clock clock;

    CreateInviteService(MemberAccess memberAccess, InvitePort invitePort, SpreadGuard spreadGuard, Clock clock) {
        this.memberAccess = memberAccess;
        this.invitePort = invitePort;
        this.spreadGuard = spreadGuard;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Invite create(long userId, long collectionId, MemberRole role) {
        memberAccess.requireOwner(userId, collectionId);
        spreadGuard.requireSocialAccount(userId);   // 게스트가 방장을 넘겨받은 경우
        Instant now = Instant.now(clock);
        Invite issued = Invite.issue(collectionId, role, userId, now);
        invitePort.findActiveByCollection(collectionId).stream()
                .filter(invite -> invite.role() == role)
                .forEach(invite -> invitePort.save(invite.revoke(now)));
        return invitePort.save(issued);
    }
}
