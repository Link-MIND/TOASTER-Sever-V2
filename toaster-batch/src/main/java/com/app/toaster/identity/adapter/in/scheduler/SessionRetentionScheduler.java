package com.app.toaster.identity.adapter.in.scheduler;

import com.app.toaster.identity.application.port.in.PurgeExpiredSessionsUseCase;
import com.app.toaster.identity.application.port.in.PurgeUnreachableGuestsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 매일 새벽(한국 시간) 만료된 refresh 세션을 지우고, 그래서 다시 들어올 수 없게 된 게스트를 탈퇴 처리한다. 서버가 한 대라 별도 잠금은 두지 않는다. 테스트에서는 꺼 두고 유스케이스를 직접 부른다.
 */
@Component
@ConditionalOnProperty(prefix = "toaster.retention", name = "enabled", havingValue = "true", matchIfMissing = true)
class SessionRetentionScheduler {

    private static final Logger log = LoggerFactory.getLogger(SessionRetentionScheduler.class);

    private final PurgeExpiredSessionsUseCase purgeExpiredSessionsUseCase;
    private final PurgeUnreachableGuestsUseCase purgeUnreachableGuestsUseCase;

    SessionRetentionScheduler(PurgeExpiredSessionsUseCase purgeExpiredSessionsUseCase,
                              PurgeUnreachableGuestsUseCase purgeUnreachableGuestsUseCase) {
        this.purgeExpiredSessionsUseCase = purgeExpiredSessionsUseCase;
        this.purgeUnreachableGuestsUseCase = purgeUnreachableGuestsUseCase;
    }

    @Scheduled(cron = "${toaster.retention.cron:0 30 4 * * *}", zone = "Asia/Seoul")
    void run() {
        try {
            int deleted = purgeExpiredSessionsUseCase.purgeExpired();
            if (deleted > 0) {
                log.info("만료 세션 {}건 삭제", deleted);
            }
        } catch (RuntimeException e) {
            log.error("만료 세션 정리 실패", e);
        }
        try {
            int guests = purgeUnreachableGuestsUseCase.purgeUnreachableGuests();
            if (guests > 0) {
                log.info("다시 들어올 수 없는 게스트 {}명 정리", guests);
            }
        } catch (RuntimeException e) {
            log.error("게스트 정리 실패", e);
        }
    }
}
