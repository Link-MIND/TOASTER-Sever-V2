package com.app.toaster.collection.application.service;

import com.app.toaster.collection.CollectionDeleted;
import com.app.toaster.collection.application.port.in.DeleteCollectionUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.collection.domain.CollectionErrorCode;
import com.app.toaster.common.error.BusinessException;
import java.time.Clock;
import java.time.Instant;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DeleteCollectionService implements DeleteCollectionUseCase {

    private final CollectionPort collectionPort;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    DeleteCollectionService(CollectionPort collectionPort, ApplicationEventPublisher events, Clock clock) {
        this.collectionPort = collectionPort;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void delete(long ownerId, long collectionId) {
        Collection collection = collectionPort.findActive(ownerId, collectionId)
                .orElseThrow(() -> new BusinessException(CollectionErrorCode.COLLECTION_NOT_FOUND));
        collectionPort.save(collection.delete(Instant.now(clock)));
        events.publishEvent(new CollectionDeleted(ownerId, collectionId));
    }
}
