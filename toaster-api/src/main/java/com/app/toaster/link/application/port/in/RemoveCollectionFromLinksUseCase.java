package com.app.toaster.link.application.port.in;

public interface RemoveCollectionFromLinksUseCase {

    void removeCollection(long ownerId, long collectionId);
}
