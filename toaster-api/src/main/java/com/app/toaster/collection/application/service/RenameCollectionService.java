package com.app.toaster.collection.application.service;

import com.app.toaster.collection.application.port.in.RenameCollectionUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.collection.domain.CollectionErrorCode;
import com.app.toaster.common.error.BusinessException;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RenameCollectionService implements RenameCollectionUseCase {

    private final CollectionPort collectionPort;
    private final Clock clock;

    RenameCollectionService(CollectionPort collectionPort, Clock clock) {
        this.collectionPort = collectionPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void rename(long ownerId, long collectionId, String title) {
        Collection collection = collectionPort.findActive(ownerId, collectionId)
                .orElseThrow(() -> new BusinessException(CollectionErrorCode.COLLECTION_NOT_FOUND));
        Collection renamed = collection.rename(title, Instant.now(clock));
        if (renamed == collection) {
            return;
        }
        boolean duplicated = collectionPort.findAllActive(ownerId).stream()
                .anyMatch(other -> !other.id().equals(collectionId) && other.title().equals(renamed.title()));
        if (duplicated) {
            throw new BusinessException(CollectionErrorCode.DUPLICATED_TITLE);
        }
        collectionPort.save(renamed);
    }
}
