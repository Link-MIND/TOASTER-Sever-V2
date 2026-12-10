package com.app.toaster.collection.application.service;

import com.app.toaster.collection.application.port.in.OpenCollectionUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.collection.domain.CollectionErrorCode;
import com.app.toaster.common.error.BusinessException;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OpenCollectionService implements OpenCollectionUseCase {

    private final CollectionPort collectionPort;
    private final Clock clock;

    OpenCollectionService(CollectionPort collectionPort, Clock clock) {
        this.collectionPort = collectionPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void open(long ownerId, long collectionId) {
        Collection collection = collectionPort.findActive(ownerId, collectionId)
                .orElseThrow(() -> new BusinessException(CollectionErrorCode.COLLECTION_NOT_FOUND));
        collectionPort.save(collection.open(Instant.now(clock)));
    }
}
