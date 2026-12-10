package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.ChangeLinkReadStatusUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ChangeLinkReadStatusController {

    private final ChangeLinkReadStatusUseCase changeLinkReadStatusUseCase;

    ChangeLinkReadStatusController(ChangeLinkReadStatusUseCase changeLinkReadStatusUseCase) {
        this.changeLinkReadStatusUseCase = changeLinkReadStatusUseCase;
    }

    @PatchMapping("/api/v1/links/{linkId}/read-status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void changeReadStatus(@CurrentUser AuthUser user, @PathVariable long linkId,
                          @Valid @RequestBody ChangeReadStatusRequest request) {
        changeLinkReadStatusUseCase.changeReadStatus(user.userId(), linkId, request.read());
    }

    record ChangeReadStatusRequest(@NotNull Boolean read) {
    }
}
