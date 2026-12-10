package com.app.toaster.share.application.port.in;

public interface ReadSharedItemUseCase {

    /**
     * 내가 읽었음을 기록한다. 올린 사람이 아닌 멤버가 처음 읽으면 토스트가 지켜진다 (탄 토스트면 되살아난다).
     */
    void read(long userId, long collectionId, long itemId);
}
