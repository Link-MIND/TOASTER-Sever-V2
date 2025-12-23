package com.app.toaster.reward.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.reward.application.port.in.VerifyAdMobRewardUseCase;
import com.app.toaster.reward.application.port.out.RewardTicketPort;
import com.app.toaster.reward.domain.RewardTicket;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class VerifyAdMobRewardService implements VerifyAdMobRewardUseCase {

    private static final Logger log = LoggerFactory.getLogger(VerifyAdMobRewardService.class);

    private final AdMobSignature signature;
    private final RewardTicketPort ticketPort;
    private final Clock clock;

    VerifyAdMobRewardService(AdMobSignature signature, RewardTicketPort ticketPort, Clock clock) {
        this.signature = signature;
        this.ticketPort = ticketPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public boolean verify(String rawQuery) {
        Optional<Map<String, String>> verified = signature.verify(rawQuery);
        if (verified.isEmpty()) {
            log.warn("AdMob SSV 서명 검증 실패");
            return false;
        }
        Map<String, String> params = verified.get();
        String transactionId = params.get("transaction_id");
        String token = params.get("custom_data");
        if (transactionId == null || token == null) {
            // AdMob 콘솔에서 콜백 URL 을 등록할 때 보내는 테스트 요청 등
            log.info("AdMob SSV: custom_data/transaction_id 없음 (테스트 요청으로 보고 무시)");
            return true;
        }
        if (ticketPort.existsByTransactionId(transactionId)) {
            return true;   // 같은 보상을 다시 보냄
        }
        Optional<RewardTicket> ticket = ticketPort.findByToken(token);
        if (ticket.isEmpty() || !String.valueOf(ticket.get().userId()).equals(params.get("user_id"))) {
            log.warn("AdMob SSV: 티켓이 없거나 사용자가 다름 (transaction={})", transactionId);
            return true;
        }
        try {
            RewardTicket earned = ticket.get().earn(transactionId, Instant.now(clock));
            if (earned != ticket.get()) {
                ticketPort.updateIf(RewardTicket.Status.PENDING, earned);
            }
        } catch (BusinessException e) {
            log.warn("AdMob SSV: 시청 기한이 지난 티켓 (transaction={})", transactionId);
        }
        return true;
    }
}
