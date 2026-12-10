package com.app.toaster.share.application.port.in;

public interface RemoveSharedMemberUseCase {

    void remove(long ownerId, long collectionId, long memberUserId);
}
