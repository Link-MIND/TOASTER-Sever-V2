package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.DeleteSharedCollectionUseCase;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DeleteSharedCollectionService implements DeleteSharedCollectionUseCase {

    private final MemberAccess memberAccess;
    private final MembershipLeaver leaver;
    private final Clock clock;

    DeleteSharedCollectionService(MemberAccess memberAccess, MembershipLeaver leaver, Clock clock) {
        this.memberAccess = memberAccess;
        this.leaver = leaver;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void delete(long userId, long collectionId) {
        var access = memberAccess.requireOwner(userId, collectionId);
        leaver.delete(access.collection(), Instant.now(clock));
    }
}
