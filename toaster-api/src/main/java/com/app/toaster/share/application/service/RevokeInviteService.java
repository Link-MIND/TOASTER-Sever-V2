package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.application.port.in.RevokeInviteUseCase;
import com.app.toaster.share.application.port.out.InvitePort;
import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.ShareErrorCode;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RevokeInviteService implements RevokeInviteUseCase {

    private final MemberAccess memberAccess;
    private final InvitePort invitePort;
    private final Clock clock;

    RevokeInviteService(MemberAccess memberAccess, InvitePort invitePort, Clock clock) {
        this.memberAccess = memberAccess;
        this.invitePort = invitePort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void revoke(long userId, long collectionId, long inviteId) {
        memberAccess.requireOwner(userId, collectionId);
        Invite invite = invitePort.findById(inviteId)
                .filter(found -> found.collectionId() == collectionId)
                .orElseThrow(() -> new BusinessException(ShareErrorCode.INVITE_NOT_FOUND));
        invitePort.save(invite.revoke(Instant.now(clock)));
    }
}
