package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.AcceptInviteUseCase;
import com.app.toaster.share.application.port.in.AcceptInviteUseCase.AcceptedInvite;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AcceptInviteController {

    private final AcceptInviteUseCase acceptInviteUseCase;

    AcceptInviteController(AcceptInviteUseCase acceptInviteUseCase) {
        this.acceptInviteUseCase = acceptInviteUseCase;
    }

    @PostMapping("/api/v1/invites/{token}/accept")
    AcceptedInvite accept(@CurrentUser AuthUser user, @PathVariable String token) {
        return acceptInviteUseCase.accept(user.userId(), token);
    }
}
