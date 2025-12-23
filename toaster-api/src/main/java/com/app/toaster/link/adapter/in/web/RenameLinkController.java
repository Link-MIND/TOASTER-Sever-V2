package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.RenameLinkUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RenameLinkController {

    private final RenameLinkUseCase renameLinkUseCase;

    RenameLinkController(RenameLinkUseCase renameLinkUseCase) {
        this.renameLinkUseCase = renameLinkUseCase;
    }

    @PatchMapping("/api/v1/links/{linkId}/title")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void rename(@CurrentUser AuthUser user, @PathVariable long linkId, @Valid @RequestBody RenameLinkRequest request) {
        renameLinkUseCase.rename(user.userId(), linkId, request.title());
    }

    record RenameLinkRequest(@NotBlank String title) {
    }
}
