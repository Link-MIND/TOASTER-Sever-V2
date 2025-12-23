package com.app.toaster.share.application.port.in;

public interface DeleteSharedCollectionUseCase {

    /**
     * 방장만. 멤버 전원이 빠지고 초대 링크도 모두 무효가 된다.
     */
    void delete(long userId, long collectionId);
}
