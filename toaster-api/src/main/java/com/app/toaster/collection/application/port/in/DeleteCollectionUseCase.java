package com.app.toaster.collection.application.port.in;

public interface DeleteCollectionUseCase {

    /**
     * 컬렉션만 지운다. 담겨 있던 링크는 그대로 남고 소속만 빠진다.
     */
    void delete(long ownerId, long collectionId);
}
