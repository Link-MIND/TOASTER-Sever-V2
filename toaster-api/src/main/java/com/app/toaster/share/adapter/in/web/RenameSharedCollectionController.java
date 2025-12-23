package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.RenameSharedCollectionUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RenameSharedCollectionController {

    private final RenameSharedCollectionUseCase renameSharedCollectionUseCase;

    RenameSharedCollectionController(RenameSharedCollectionUseCase renameSharedCollectionUseCase) {
        this.renameSharedCollectionUseCase = renameSharedCollectionUseCase;
    }

    @PatchMapping("/api/v1/shared-collections/{collectionId}/title")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void rename(@CurrentUser AuthUser user, @PathVariable long collectionId, @Valid @RequestBody RenameRequest request) {
        renameSharedCollectionUseCase.rename(user.userId(), collectionId, request.title());
    }

    record RenameRequest(@NotBlank String title) {
    }
}
