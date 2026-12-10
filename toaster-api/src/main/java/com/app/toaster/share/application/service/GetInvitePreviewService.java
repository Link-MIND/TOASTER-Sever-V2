package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.application.port.in.GetInvitePreviewUseCase;
import com.app.toaster.share.application.port.out.InvitePort;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.SharedCollectionPort;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.application.port.out.UserNicknamePort;
import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedCollection;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetInvitePreviewService implements GetInvitePreviewUseCase {

    private final InvitePort invitePort;
    private final SharedCollectionPort collectionPort;
    private final MemberPort memberPort;
    private final SharedItemPort itemPort;
    private final UserNicknamePort nicknamePort;
    private final Clock clock;

    GetInvitePreviewService(InvitePort invitePort, SharedCollectionPort collectionPort, MemberPort memberPort,
                            SharedItemPort itemPort, UserNicknamePort nicknamePort, Clock clock) {
        this.invitePort = invitePort;
        this.collectionPort = collectionPort;
        this.memberPort = memberPort;
        this.itemPort = itemPort;
        this.nicknamePort = nicknamePort;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public InvitePreview preview(String token) {
        Invite invite = invitePort.findByToken(token).filter(found -> found.isUsableAt(Instant.now(clock)))
                .orElseThrow(() -> new BusinessException(ShareErrorCode.INVITE_NOT_FOUND));
        SharedCollection collection = collectionPort.findActive(invite.collectionId())
                .orElseThrow(() -> new BusinessException(ShareErrorCode.INVITE_NOT_FOUND));
        String ownerNickname = nicknamePort.findNicknames(Set.of(collection.ownerId())).get(collection.ownerId());
        return new InvitePreview(collection.title(), ownerNickname, memberPort.count(collection.id()),
                itemPort.countActive(collection.id()), invite.role());
    }
}
