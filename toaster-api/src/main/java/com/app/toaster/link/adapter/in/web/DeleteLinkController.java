package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.DeleteLinkUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DeleteLinkController {

    private final DeleteLinkUseCase deleteLinkUseCase;

    DeleteLinkController(DeleteLinkUseCase deleteLinkUseCase) {
        this.deleteLinkUseCase = deleteLinkUseCase;
    }

    @DeleteMapping("/api/v1/links/{linkId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@CurrentUser AuthUser user, @PathVariable long linkId) {
        deleteLinkUseCase.delete(user.userId(), linkId);
    }
}
