package com.app.toaster.reward.adapter.in.scheduler;

import com.app.toaster.reward.application.port.in.PurgeOldRewardTicketsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 매일 새벽(한국 시간) 30일 지난 광고 시청 기록을 지운다. 서버가 한 대라 별도 잠금은 두지 않는다. 테스트에서는 꺼 두고 유스케이스를 직접 부른다.
 */
@Component
@ConditionalOnProperty(prefix = "toaster.retention", name = "enabled", havingValue = "true", matchIfMissing = true)
class RewardTicketRetentionScheduler {

    private static final Logger log = LoggerFactory.getLogger(RewardTicketRetentionScheduler.class);

    private final PurgeOldRewardTicketsUseCase purgeOldRewardTicketsUseCase;

    RewardTicketRetentionScheduler(PurgeOldRewardTicketsUseCase purgeOldRewardTicketsUseCase) {
        this.purgeOldRewardTicketsUseCase = purgeOldRewardTicketsUseCase;
    }

    @Scheduled(cron = "${toaster.retention.cron:0 30 4 * * *}", zone = "Asia/Seoul")
    void run() {
        try {
            int deleted = purgeOldRewardTicketsUseCase.purgeOld();
            if (deleted > 0) {
                log.info("지난 리워드 티켓 {}건 삭제", deleted);
            }
        } catch (RuntimeException e) {
            log.error("지난 리워드 티켓 정리 실패", e);
        }
    }
}
