package com.app.toaster.collection.application.service;

import com.app.toaster.collection.application.port.in.GetCollectionsUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.domain.Collection;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetCollectionsService implements GetCollectionsUseCase {

    private final CollectionPort collectionPort;

    GetCollectionsService(CollectionPort collectionPort) {
        this.collectionPort = collectionPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Collection> getCollections(long ownerId, CollectionSort sort) {
        return collectionPort.findAllActive(ownerId).stream()
                .sorted(switch (sort) {
                    case MANUAL -> Collection.BY_SORT_ORDER;
                    case RECENTLY_OPENED -> Collection.BY_RECENTLY_OPENED;
                })
                .toList();
    }
}
