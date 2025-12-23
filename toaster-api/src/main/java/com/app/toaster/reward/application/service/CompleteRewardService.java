package com.app.toaster.reward.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.reward.application.port.in.CompleteRewardUseCase;
import com.app.toaster.reward.application.port.out.RewardEffectPort;
import com.app.toaster.reward.application.port.out.RewardTicketPort;
import com.app.toaster.reward.domain.RewardErrorCode;
import com.app.toaster.reward.domain.RewardTicket;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CompleteRewardService implements CompleteRewardUseCase {

    private final RewardTicketPort ticketPort;
    private final RewardEffectPort effects;
    private final Clock clock;

    CompleteRewardService(RewardTicketPort ticketPort, RewardEffectPort effects, Clock clock) {
        this.ticketPort = ticketPort;
        this.effects = effects;
        this.clock = clock;
    }

    /**
     * 티켓 상태 변경과 보상 적용이 한 트랜잭션이라, 적용이 실패하면 티켓도 그대로 남아 다시 누를 수 있다.
     */
    @Override
    @Transactional
    public Completed complete(long userId, String token) {
        RewardTicket ticket = ticketPort.findByToken(token)
                .filter(found -> found.userId() == userId)
                .orElseThrow(() -> new BusinessException(RewardErrorCode.REWARD_NOT_FOUND));
        if (ticket.isCompleted()) {
            return new Completed(ticket.action(), false, null, null);
        }
        RewardTicket completed = ticket.complete(Instant.now(clock));
        if (!ticketPort.updateIf(RewardTicket.Status.EARNED, completed)) {
            return new Completed(ticket.action(), false, null, null);   // 다른 요청이 먼저 완료함 (두 번 누름)
        }
        return switch (ticket.action()) {
            case REVIVE_BURNT_TOAST, EXTEND_TOAST -> new Completed(ticket.action(),
                    effects.keepToastAlive(userId, ticket.collectionId(), ticket.itemId()), null, null);
            case SAVE_TOAST_TO_MY_LINKS -> new Completed(ticket.action(), true,
                    effects.saveToastToMyLinks(userId, ticket.collectionId(), ticket.itemId()), null);
            case ADD_COLLECTION_SLOTS -> effects.canGrowCollectionLimit(userId)
                    ? new Completed(ticket.action(), true, null, effects.growCollectionLimit(userId))
                    : new Completed(ticket.action(), false, null, null);   // 그 사이 최대치에 닿음
        };
    }
}
