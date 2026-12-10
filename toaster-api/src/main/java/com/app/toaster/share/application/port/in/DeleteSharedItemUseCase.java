package com.app.toaster.share.application.port.in;

public interface DeleteSharedItemUseCase {

    /**
     * 올린 사람 본인 또는 방장만.
     */
    void delete(long userId, long collectionId, long itemId);
}
