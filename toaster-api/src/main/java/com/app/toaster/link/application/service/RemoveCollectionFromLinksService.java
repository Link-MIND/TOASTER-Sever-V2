package com.app.toaster.link.application.service;

import com.app.toaster.link.application.port.in.RemoveCollectionFromLinksUseCase;
import com.app.toaster.link.application.port.out.LinkPort;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RemoveCollectionFromLinksService implements RemoveCollectionFromLinksUseCase {

    private final LinkPort linkPort;
    private final Clock clock;

    RemoveCollectionFromLinksService(LinkPort linkPort, Clock clock) {
        this.linkPort = linkPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void removeCollection(long ownerId, long collectionId) {
        linkPort.removeCollection(ownerId, collectionId, Instant.now(clock));
    }
}
