package com.app.toaster.reward.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.reward.application.port.in.CreateRewardTicketUseCase;
import com.app.toaster.reward.application.port.in.CreateRewardTicketUseCase.Ticket;
import com.app.toaster.reward.domain.RewardAction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 리워드 광고를 보여주기 전에 부른다. 받은 token 을 광고 요청의 SSV customRewardText 로, 사용자 id 를 userIdentifier 로 싣는다.
 */
@RestController
class CreateRewardTicketController {

    private final CreateRewardTicketUseCase createRewardTicketUseCase;

    CreateRewardTicketController(CreateRewardTicketUseCase createRewardTicketUseCase) {
        this.createRewardTicketUseCase = createRewardTicketUseCase;
    }

    @PostMapping("/api/v1/rewards")
    @ResponseStatus(HttpStatus.CREATED)
    Ticket create(@CurrentUser AuthUser user, @Valid @RequestBody CreateRewardRequest request) {
        return createRewardTicketUseCase.create(user.userId(), request.action(), request.collectionId(), request.itemId());
    }

    /**
     * @param collectionId 공용 토스트 보상(REVIVE_BURNT_TOAST, EXTEND_TOAST, SAVE_TOAST_TO_MY_LINKS)일 때
     * @param itemId       공용 토스트 보상일 때
     */
    record CreateRewardRequest(@NotNull RewardAction action, Long collectionId, Long itemId) {
    }
}
