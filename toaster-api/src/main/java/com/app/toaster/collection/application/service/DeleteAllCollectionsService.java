package com.app.toaster.collection.application.service;

import com.app.toaster.collection.application.port.in.DeleteAllCollectionsUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.application.port.out.CollectionQuotaPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DeleteAllCollectionsService implements DeleteAllCollectionsUseCase {

    private final CollectionPort collectionPort;
    private final CollectionQuotaPort quotaPort;

    DeleteAllCollectionsService(CollectionPort collectionPort, CollectionQuotaPort quotaPort) {
        this.collectionPort = collectionPort;
        this.quotaPort = quotaPort;
    }

    @Override
    @Transactional
    public void deleteAllOf(long ownerId) {
        collectionPort.deleteAllByOwnerId(ownerId);
        quotaPort.deleteBonus(ownerId);
    }
}
