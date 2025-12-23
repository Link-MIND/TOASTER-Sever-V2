package com.app.toaster.collection.application.port.in;

public interface OpenCollectionUseCase {

    void open(long ownerId, long collectionId);
}
