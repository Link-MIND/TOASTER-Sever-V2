package com.app.toaster.link.application.port.in;

import java.util.Set;

public interface AssignLinkCollectionsUseCase {

    /**
     * 링크가 담긴 컬렉션을 통째로 바꾼다. 빈 집합이면 미분류로.
     */
    void assign(long ownerId, long linkId, Set<Long> collectionIds);
}
