package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.LeaveSharedCollectionUseCase;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class LeaveSharedCollectionService implements LeaveSharedCollectionUseCase {

    private final MemberAccess memberAccess;
    private final MembershipLeaver leaver;
    private final Clock clock;

    LeaveSharedCollectionService(MemberAccess memberAccess, MembershipLeaver leaver, Clock clock) {
        this.memberAccess = memberAccess;
        this.leaver = leaver;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void leave(long userId, long collectionId) {
        var access = memberAccess.require(userId, collectionId);
        leaver.leave(access.collection(), userId, Instant.now(clock));
    }
}
