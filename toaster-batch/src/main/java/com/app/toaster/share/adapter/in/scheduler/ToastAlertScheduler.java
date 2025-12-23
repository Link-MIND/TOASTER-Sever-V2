package com.app.toaster.share.adapter.in.scheduler;

import com.app.toaster.share.application.port.in.SendToastAlertsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 몇 분마다 탈 토스트 알림을 보낸다. 서버가 한 대라 별도 잠금은 두지 않는다 (같은 알림은 DB 기록으로 한 번만 나간다).
 * 테스트에서는 꺼 두고 유스케이스를 직접 부른다.
 */
@Component
@ConditionalOnProperty(prefix = "toaster.share.alerts", name = "enabled", havingValue = "true", matchIfMissing = true)
class ToastAlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(ToastAlertScheduler.class);

    private final SendToastAlertsUseCase sendToastAlertsUseCase;

    ToastAlertScheduler(SendToastAlertsUseCase sendToastAlertsUseCase) {
        this.sendToastAlertsUseCase = sendToastAlertsUseCase;
    }

    @Scheduled(fixedDelayString = "${toaster.share.alerts.interval:PT5M}", initialDelayString = "PT1M")
    void run() {
        try {
            int sent = sendToastAlertsUseCase.sendDueAlerts();
            if (sent > 0) {
                log.info("탈 토스트 알림 {}건 발행", sent);
            }
        } catch (RuntimeException e) {
            log.error("탈 토스트 알림 작업 실패", e);
        }
    }
}
