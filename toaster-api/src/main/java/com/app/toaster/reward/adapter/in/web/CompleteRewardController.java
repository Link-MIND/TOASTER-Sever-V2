package com.app.toaster.reward.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.reward.application.port.in.CompleteRewardUseCase;
import com.app.toaster.reward.application.port.in.CompleteRewardUseCase.Completed;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 광고가 끝난 뒤 "완료하기". 409 REWARD_NOT_VERIFIED 면 AdMob 의 확인이 아직 안 온 것이라 잠시 뒤 다시 누르면 된다.
 */
@RestController
class CompleteRewardController {

    private final CompleteRewardUseCase completeRewardUseCase;

    CompleteRewardController(CompleteRewardUseCase completeRewardUseCase) {
        this.completeRewardUseCase = completeRewardUseCase;
    }

    @PostMapping("/api/v1/rewards/{token}/complete")
    Completed complete(@CurrentUser AuthUser user, @PathVariable String token) {
        return completeRewardUseCase.complete(user.userId(), token);
    }
}
