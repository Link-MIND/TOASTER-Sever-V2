package com.app.toaster.push.adapter.in.event;

import com.app.toaster.push.application.port.in.SendSharedToastAlertUseCase;
import com.app.toaster.share.SharedToastAlert;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * 알림 기록이 커밋된 뒤 비동기로 보낸다. 발송이 느리거나 실패해도 share 쪽 작업에는 영향이 없다.
 */
@Component
class SharedToastAlertListener {

    private final SendSharedToastAlertUseCase sendSharedToastAlertUseCase;

    SharedToastAlertListener(SendSharedToastAlertUseCase sendSharedToastAlertUseCase) {
        this.sendSharedToastAlertUseCase = sendSharedToastAlertUseCase;
    }

    @ApplicationModuleListener
    void on(SharedToastAlert alert) {
        sendSharedToastAlertUseCase.send(alert);
    }
}
