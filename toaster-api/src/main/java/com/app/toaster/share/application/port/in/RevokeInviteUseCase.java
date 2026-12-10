package com.app.toaster.share.application.port.in;

public interface RevokeInviteUseCase {

    void revoke(long userId, long collectionId, long inviteId);
}
