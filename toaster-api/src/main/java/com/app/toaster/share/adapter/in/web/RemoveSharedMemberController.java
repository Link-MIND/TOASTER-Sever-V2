package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.RemoveSharedMemberUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RemoveSharedMemberController {

    private final RemoveSharedMemberUseCase removeSharedMemberUseCase;

    RemoveSharedMemberController(RemoveSharedMemberUseCase removeSharedMemberUseCase) {
        this.removeSharedMemberUseCase = removeSharedMemberUseCase;
    }

    @DeleteMapping("/api/v1/shared-collections/{collectionId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@CurrentUser AuthUser user, @PathVariable long collectionId, @PathVariable long userId) {
        removeSharedMemberUseCase.remove(user.userId(), collectionId, userId);
    }
}
