package com.app.toaster.share.adapter.in.scheduler;

import com.app.toaster.share.application.port.in.PurgeOldToastAlertsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 매일 새벽(한국 시간) 30일 지난 탈 토스트 알림 발송 기록을 지운다. 서버가 한 대라 별도 잠금은 두지 않는다. 테스트에서는 꺼 두고 유스케이스를 직접 부른다.
 */
@Component
@ConditionalOnProperty(prefix = "toaster.retention", name = "enabled", havingValue = "true", matchIfMissing = true)
class ToastAlertRetentionScheduler {

    private static final Logger log = LoggerFactory.getLogger(ToastAlertRetentionScheduler.class);

    private final PurgeOldToastAlertsUseCase purgeOldToastAlertsUseCase;

    ToastAlertRetentionScheduler(PurgeOldToastAlertsUseCase purgeOldToastAlertsUseCase) {
        this.purgeOldToastAlertsUseCase = purgeOldToastAlertsUseCase;
    }

    @Scheduled(cron = "${toaster.retention.cron:0 30 4 * * *}", zone = "Asia/Seoul")
    void run() {
        try {
            int deleted = purgeOldToastAlertsUseCase.purgeOld();
            if (deleted > 0) {
                log.info("지난 알림 기록 {}건 삭제", deleted);
            }
        } catch (RuntimeException e) {
            log.error("지난 알림 기록 정리 실패", e);
        }
    }
}
