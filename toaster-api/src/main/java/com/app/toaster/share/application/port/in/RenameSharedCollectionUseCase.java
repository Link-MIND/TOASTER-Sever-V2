package com.app.toaster.share.application.port.in;

public interface RenameSharedCollectionUseCase {

    void rename(long userId, long collectionId, String title);
}
