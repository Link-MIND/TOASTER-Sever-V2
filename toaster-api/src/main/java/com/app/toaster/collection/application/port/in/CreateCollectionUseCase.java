package com.app.toaster.collection.application.port.in;

import com.app.toaster.collection.domain.Collection;

public interface CreateCollectionUseCase {

    /**
     * 맨 뒤에 추가한다.
     */
    Collection create(long ownerId, String title);
}
