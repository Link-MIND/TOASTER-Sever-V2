package com.app.toaster.link.adapter.in.event;

import com.app.toaster.identity.UserWithdrawn;
import com.app.toaster.link.application.port.in.DeleteAllLinksUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 탈퇴 트랜잭션 안에서 동기로 실행된다. 링크 삭제가 실패하면 탈퇴도 롤백된다.
 */
@Component("linkUserWithdrawnListener")
class UserWithdrawnListener {

    private final DeleteAllLinksUseCase deleteAllLinksUseCase;

    UserWithdrawnListener(DeleteAllLinksUseCase deleteAllLinksUseCase) {
        this.deleteAllLinksUseCase = deleteAllLinksUseCase;
    }

    @EventListener
    void on(UserWithdrawn event) {
        deleteAllLinksUseCase.deleteAllOf(event.userId());
    }
}
