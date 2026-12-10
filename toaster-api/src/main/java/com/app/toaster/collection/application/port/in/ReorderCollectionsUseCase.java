package com.app.toaster.collection.application.port.in;

import java.util.List;

public interface ReorderCollectionsUseCase {

    /**
     * @param orderedIds 살아있는 컬렉션 전체의 새 순서. 하나라도 빠지거나 남으면 INVALID_ORDER
     */
    void reorder(long ownerId, List<Long> orderedIds);
}
