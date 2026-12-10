package com.app.toaster.reward.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.reward.application.port.in.CreateRewardTicketUseCase;
import com.app.toaster.reward.application.port.out.RewardEffectPort;
import com.app.toaster.reward.application.port.out.RewardEffectPort.ToastState;
import com.app.toaster.reward.application.port.out.RewardTicketPort;
import com.app.toaster.reward.domain.RewardAction;
import com.app.toaster.reward.domain.RewardErrorCode;
import com.app.toaster.reward.domain.RewardTicket;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CreateRewardTicketService implements CreateRewardTicketUseCase {

    /** 하루 한도를 세는 날짜 기준 */
    static final ZoneId DAY_ZONE = ZoneId.of("Asia/Seoul");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RewardTicketPort ticketPort;
    private final RewardEffectPort effects;
    private final Clock clock;

    CreateRewardTicketService(RewardTicketPort ticketPort, RewardEffectPort effects, Clock clock) {
        this.ticketPort = ticketPort;
        this.effects = effects;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Ticket create(long userId, RewardAction action, Long collectionId, Long itemId) {
        Instant now = Instant.now(clock);
        Instant startOfToday = LocalDate.now(clock.withZone(DAY_ZONE)).atStartOfDay(DAY_ZONE).toInstant();
        if (ticketPort.countEarnedSince(userId, startOfToday) >= RewardTicket.DAILY_LIMIT) {
            throw new BusinessException(RewardErrorCode.REWARD_DAILY_LIMIT);
        }
        RewardTicket ticket = RewardTicket.issue(newToken(), userId, action, collectionId, itemId, now);
        requireApplicable(ticket);
        ticketPort.insert(ticket);
        return new Ticket(ticket.token(), action, now.plus(RewardTicket.WATCH_WINDOW));
    }

    /**
     * 광고를 보고 나서 "받을 수 없어요" 가 되지 않게 미리 확인한다. 멤버가 아니면 여기서 404.
     */
    private void requireApplicable(RewardTicket ticket) {
        boolean applicable = switch (ticket.action()) {
            case REVIVE_BURNT_TOAST -> toastState(ticket) == ToastState.BURNT;
            case EXTEND_TOAST -> toastState(ticket) == ToastState.TOASTING;
            case SAVE_TOAST_TO_MY_LINKS -> toastState(ticket) != null;
            case ADD_COLLECTION_SLOTS -> effects.canGrowCollectionLimit(ticket.userId());
        };
        if (!applicable) {
            throw new BusinessException(RewardErrorCode.REWARD_NOT_APPLICABLE);
        }
    }

    private ToastState toastState(RewardTicket ticket) {
        return effects.toastState(ticket.userId(), ticket.collectionId(), ticket.itemId());
    }

    private static String newToken() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
