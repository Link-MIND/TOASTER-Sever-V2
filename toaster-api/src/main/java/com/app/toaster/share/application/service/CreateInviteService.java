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
    private final Clock clock;

    CreateInviteService(MemberAccess memberAccess, InvitePort invitePort, Clock clock) {
        this.memberAccess = memberAccess;
        this.invitePort = invitePort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Invite create(long userId, long collectionId, MemberRole role) {
        memberAccess.requireOwner(userId, collectionId);
        Instant now = Instant.now(clock);
        Invite issued = Invite.issue(collectionId, role, userId, now);
        invitePort.findActiveByCollection(collectionId).stream()
                .filter(invite -> invite.role() == role)
                .forEach(invite -> invitePort.save(invite.revoke(now)));
        return invitePort.save(issued);
    }
}
