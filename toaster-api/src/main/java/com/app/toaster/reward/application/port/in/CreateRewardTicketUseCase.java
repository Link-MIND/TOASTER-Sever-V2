package com.app.toaster.reward.application.port.in;

import com.app.toaster.reward.domain.RewardAction;
import java.time.Instant;

public interface CreateRewardTicketUseCase {

    /**
     * 광고를 보여주기 전에 부른다. 지금 받을 수 없는 보상(예: 안 탄 토스트 되살리기, 하루 한도 초과)이면 광고를 보기 전에 거절한다.
     *
     * @param collectionId 토스트 보상일 때만
     * @param itemId       토스트 보상일 때만
     */
    Ticket create(long userId, RewardAction action, Long collectionId, Long itemId);

    /**
     * @param token     광고 요청의 ServerSideVerificationOptions.customRewardText 에 그대로 넣는다
     * @param watchUntil 이 시각까지 광고를 끝까지 봐야 한다
     */
    record Ticket(String token, RewardAction action, Instant watchUntil) {
    }
}
