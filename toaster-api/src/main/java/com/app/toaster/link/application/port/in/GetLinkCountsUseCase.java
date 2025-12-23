package com.app.toaster.link.application.port.in;

import java.util.List;

public interface GetLinkCountsUseCase {

    LinkCounts getCounts(long ownerId);

    record Count(long total, long unread) {
    }

    record CollectionCount(long collectionId, Count count) {
    }

    /**
     * @param collections 링크가 하나 이상 담긴 컬렉션만 들어 있다 (없으면 0개로 보면 된다)
     */
    record LinkCounts(Count all, Count unassigned, List<CollectionCount> collections) {
    }
}
