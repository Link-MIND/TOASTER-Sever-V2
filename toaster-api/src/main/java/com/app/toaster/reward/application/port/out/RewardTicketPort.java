package com.app.toaster.reward.application.port.out;

import com.app.toaster.reward.domain.RewardTicket;
import java.time.Instant;
import java.util.Optional;

public interface RewardTicketPort {

    Optional<RewardTicket> findByToken(String token);

    boolean existsByTransactionId(String transactionId);

    /**
     * from 이후 광고 시청이 확인된(EARNED, COMPLETED) 티켓 수.
     */
    int countEarnedSince(long userId, Instant from);

    void insert(RewardTicket ticket);

    /**
     * 저장된 상태가 expected 일 때만 바꾼다. 동시에 두 번 눌러도 한 번만 성공한다.
     *
     * @return 바꿨으면 true
     */
    boolean updateIf(RewardTicket.Status expected, RewardTicket ticket);

    /**
     * @return 지운 수
     */
    int deleteCreatedBefore(Instant cutoff);
}
