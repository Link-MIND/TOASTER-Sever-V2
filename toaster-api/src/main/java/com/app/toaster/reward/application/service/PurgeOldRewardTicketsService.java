package com.app.toaster.reward.application.service;

import com.app.toaster.reward.application.port.in.PurgeOldRewardTicketsUseCase;
import com.app.toaster.reward.application.port.out.RewardTicketPort;
import java.time.Clock;
import java.time.Duration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 광고 시청 기록은 30일만 둔다. 하루 횟수 제한은 오늘 것만, AdMob 의 같은 보상 재전송(transaction_id 중복)은
 * 길어야 며칠 안이라 30일이면 충분하다. 탈퇴한 사용자의 티켓도 여기서 정리된다.
 */
@Service
class PurgeOldRewardTicketsService implements PurgeOldRewardTicketsUseCase {

    static final Duration RETENTION = Duration.ofDays(30);

    private final RewardTicketPort rewardTicketPort;
    private final Clock clock;

    PurgeOldRewardTicketsService(RewardTicketPort rewardTicketPort, Clock clock) {
        this.rewardTicketPort = rewardTicketPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public int purgeOld() {
        return rewardTicketPort.deleteCreatedBefore(clock.instant().minus(RETENTION));
    }
}
