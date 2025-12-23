package com.app.toaster.collection.application.port.out;

import com.app.toaster.collection.domain.Collection;
import com.app.toaster.common.sync.SyncCursor;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CollectionPort {

    Optional<Collection> findActive(long ownerId, long collectionId);

    /**
     * 사용자당 최대 200개(Collection.MAX_PER_USER)라 전부 읽어도 된다.
     */
    List<Collection> findAllActive(long ownerId);

    Set<Long> findActiveIds(long ownerId, Set<Long> ids);

    List<Collection> findChangedSince(long ownerId, SyncCursor since, int size);

    Collection save(Collection collection);

    void deleteAllByOwnerId(long ownerId);
}
