package com.app.toaster.link.adapter.in.event;

import com.app.toaster.collection.CollectionDeleted;
import com.app.toaster.link.application.port.in.RemoveCollectionFromLinksUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 컬렉션 삭제 트랜잭션 안에서 동기로 실행된다. 링크는 남기고 소속만 뺀다.
 */
@Component
class CollectionDeletedListener {

    private final RemoveCollectionFromLinksUseCase removeCollectionFromLinksUseCase;

    CollectionDeletedListener(RemoveCollectionFromLinksUseCase removeCollectionFromLinksUseCase) {
        this.removeCollectionFromLinksUseCase = removeCollectionFromLinksUseCase;
    }

    @EventListener
    void on(CollectionDeleted event) {
        removeCollectionFromLinksUseCase.removeCollection(event.ownerId(), event.collectionId());
    }
}
