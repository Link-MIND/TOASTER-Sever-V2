package com.app.toaster.reward.application.port.in;

public interface PurgeOldRewardTicketsUseCase {

    /**
     * @return 지운 티켓 수
     */
    int purgeOld();
}
