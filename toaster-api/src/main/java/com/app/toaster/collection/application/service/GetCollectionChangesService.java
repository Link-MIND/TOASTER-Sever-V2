package com.app.toaster.collection.application.service;

import com.app.toaster.collection.application.port.in.GetCollectionChangesUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.common.sync.SyncCursor;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetCollectionChangesService implements GetCollectionChangesUseCase {

    private static final int MAX_PAGE_SIZE = 500;

    private final CollectionPort collectionPort;

    GetCollectionChangesService(CollectionPort collectionPort) {
        this.collectionPort = collectionPort;
    }

    @Override
    @Transactional(readOnly = true)
    public CollectionChanges getChanges(long ownerId, SyncCursor since, int size) {
        int limit = Math.clamp(size, 1, MAX_PAGE_SIZE);
        List<Collection> changed = collectionPort.findChangedSince(ownerId, since, limit + 1);
        boolean hasMore = changed.size() > limit;
        List<Collection> page = hasMore ? changed.subList(0, limit) : changed;
        SyncCursor next = page.isEmpty() ? since : new SyncCursor(page.getLast().updatedAt(), page.getLast().id());
        return new CollectionChanges(page, next, hasMore);
    }
}
