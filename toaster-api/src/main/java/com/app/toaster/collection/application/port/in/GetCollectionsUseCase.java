package com.app.toaster.collection.application.port.in;

import com.app.toaster.collection.domain.Collection;
import java.util.List;

public interface GetCollectionsUseCase {

    List<Collection> getCollections(long ownerId, CollectionSort sort);

    enum CollectionSort {
        /** 사용자가 정한 순서 */
        MANUAL,
        /** 최근 열어본 순 (안 열어본 것은 뒤로) */
        RECENTLY_OPENED
    }
}
