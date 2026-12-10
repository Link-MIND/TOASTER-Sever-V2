package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.LeaveSharedCollectionUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LeaveSharedCollectionController {

    private final LeaveSharedCollectionUseCase leaveSharedCollectionUseCase;

    LeaveSharedCollectionController(LeaveSharedCollectionUseCase leaveSharedCollectionUseCase) {
        this.leaveSharedCollectionUseCase = leaveSharedCollectionUseCase;
    }

    @DeleteMapping("/api/v1/shared-collections/{collectionId}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void leave(@CurrentUser AuthUser user, @PathVariable long collectionId) {
        leaveSharedCollectionUseCase.leave(user.userId(), collectionId);
    }
}
