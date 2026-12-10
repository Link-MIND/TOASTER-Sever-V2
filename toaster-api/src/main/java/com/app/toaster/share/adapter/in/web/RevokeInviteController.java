package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.RevokeInviteUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RevokeInviteController {

    private final RevokeInviteUseCase revokeInviteUseCase;

    RevokeInviteController(RevokeInviteUseCase revokeInviteUseCase) {
        this.revokeInviteUseCase = revokeInviteUseCase;
    }

    @DeleteMapping("/api/v1/shared-collections/{collectionId}/invites/{inviteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revoke(@CurrentUser AuthUser user, @PathVariable long collectionId, @PathVariable long inviteId) {
        revokeInviteUseCase.revoke(user.userId(), collectionId, inviteId);
    }
}
