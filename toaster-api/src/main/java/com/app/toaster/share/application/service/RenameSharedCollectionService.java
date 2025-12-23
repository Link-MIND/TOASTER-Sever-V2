package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.RenameSharedCollectionUseCase;
import com.app.toaster.share.application.port.out.SharedCollectionPort;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RenameSharedCollectionService implements RenameSharedCollectionUseCase {

    private final MemberAccess memberAccess;
    private final SharedCollectionPort collectionPort;
    private final Clock clock;

    RenameSharedCollectionService(MemberAccess memberAccess, SharedCollectionPort collectionPort, Clock clock) {
        this.memberAccess = memberAccess;
        this.collectionPort = collectionPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void rename(long userId, long collectionId, String title) {
        var access = memberAccess.requireOwner(userId, collectionId);
        collectionPort.save(access.collection().rename(title, Instant.now(clock)));
    }
}
