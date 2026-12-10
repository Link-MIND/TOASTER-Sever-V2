package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.application.port.in.AcceptInviteUseCase;
import com.app.toaster.share.application.port.out.InvitePort;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.SharedCollectionPort;
import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.Member;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedCollection;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AcceptInviteService implements AcceptInviteUseCase {

    private final InvitePort invitePort;
    private final SharedCollectionPort collectionPort;
    private final MemberPort memberPort;
    private final Clock clock;

    AcceptInviteService(InvitePort invitePort, SharedCollectionPort collectionPort, MemberPort memberPort, Clock clock) {
        this.invitePort = invitePort;
        this.collectionPort = collectionPort;
        this.memberPort = memberPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public AcceptedInvite accept(long userId, String token) {
        Instant now = Instant.now(clock);
        Invite invite = invitePort.findByToken(token).filter(found -> found.isUsableAt(now))
                .orElseThrow(() -> new BusinessException(ShareErrorCode.INVITE_NOT_FOUND));
        SharedCollection collection = collectionPort.findActive(invite.collectionId())
                .orElseThrow(() -> new BusinessException(ShareErrorCode.INVITE_NOT_FOUND));

        Optional<Member> existing = memberPort.find(collection.id(), userId);
        if (existing.isPresent()) {
            Member member = existing.get();
            if (invite.role().outranks(member.role())) {
                member = memberPort.save(member.withRole(invite.role()));
            }
            return new AcceptedInvite(collection.id(), member.role());
        }
        if (memberPort.count(collection.id()) >= SharedCollection.MAX_MEMBERS) {
            throw new BusinessException(ShareErrorCode.MEMBER_LIMIT_EXCEEDED);
        }
        Member joined = memberPort.save(Member.join(collection.id(), userId, invite.role(), now));
        return new AcceptedInvite(collection.id(), joined.role());
    }
}
