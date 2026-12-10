package com.app.toaster.collection.adapter.in.event;

import com.app.toaster.collection.application.port.in.DeleteAllCollectionsUseCase;
import com.app.toaster.identity.UserWithdrawn;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 탈퇴 트랜잭션 안에서 동기로 실행된다.
 */
@Component("collectionUserWithdrawnListener")
class UserWithdrawnListener {

    private final DeleteAllCollectionsUseCase deleteAllCollectionsUseCase;

    UserWithdrawnListener(DeleteAllCollectionsUseCase deleteAllCollectionsUseCase) {
        this.deleteAllCollectionsUseCase = deleteAllCollectionsUseCase;
    }

    @EventListener
    void on(UserWithdrawn event) {
        deleteAllCollectionsUseCase.deleteAllOf(event.userId());
    }
}
