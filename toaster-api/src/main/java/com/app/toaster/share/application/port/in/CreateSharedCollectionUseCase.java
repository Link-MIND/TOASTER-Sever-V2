package com.app.toaster.share.application.port.in;

public interface CreateSharedCollectionUseCase {

    /**
     * 만든 사람이 방장(OWNER) 이 된다.
     */
    SharedCollectionSummary create(long userId, String title);
}
