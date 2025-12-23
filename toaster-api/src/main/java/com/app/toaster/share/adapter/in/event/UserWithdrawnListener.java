package com.app.toaster.share.adapter.in.event;

import com.app.toaster.identity.UserWithdrawn;
import com.app.toaster.share.application.port.in.LeaveAllSharedCollectionsUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 탈퇴 트랜잭션 안에서 동기로 실행된다. 방장이던 컬렉션은 가장 오래된 멤버에게 위임된다.
 */
@Component("shareUserWithdrawnListener")
class UserWithdrawnListener {

    private final LeaveAllSharedCollectionsUseCase leaveAllSharedCollectionsUseCase;

    UserWithdrawnListener(LeaveAllSharedCollectionsUseCase leaveAllSharedCollectionsUseCase) {
        this.leaveAllSharedCollectionsUseCase = leaveAllSharedCollectionsUseCase;
    }

    @EventListener
    void on(UserWithdrawn event) {
        leaveAllSharedCollectionsUseCase.leaveAll(event.userId());
    }
}
