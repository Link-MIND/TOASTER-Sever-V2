package com.app.toaster.collection.application.port.in;

public interface RenameCollectionUseCase {

    void rename(long ownerId, long collectionId, String title);
}
