package com.app.toaster.share.application.port.in;

public interface LeaveSharedCollectionUseCase {

    /**
     * 방장이 나가면 가장 먼저 참여한 멤버에게 위임하고, 남은 멤버가 없으면 컬렉션을 지운다.
     * 내가 올린 링크는 남는다.
     */
    void leave(long userId, long collectionId);
}
