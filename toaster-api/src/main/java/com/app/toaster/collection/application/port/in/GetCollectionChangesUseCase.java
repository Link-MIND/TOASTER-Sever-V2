package com.app.toaster.collection.application.port.in;

import com.app.toaster.collection.domain.Collection;
import com.app.toaster.common.sync.SyncCursor;
import java.util.List;

public interface GetCollectionChangesUseCase {

    CollectionChanges getChanges(long ownerId, SyncCursor since, int size);

    record CollectionChanges(List<Collection> items, SyncCursor nextCursor, boolean hasMore) {
    }
}
