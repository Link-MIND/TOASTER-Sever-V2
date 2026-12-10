package com.app.toaster.link.application.port.out;

import java.util.Set;

public interface CollectionOwnershipPort {

    /**
     * 모두 ownerId 소유의 살아있는 컬렉션이면 true.
     */
    boolean ownsAll(long ownerId, Set<Long> collectionIds);
}
