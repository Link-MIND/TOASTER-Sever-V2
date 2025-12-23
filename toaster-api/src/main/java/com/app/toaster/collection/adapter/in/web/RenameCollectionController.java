package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.application.port.in.RenameCollectionUseCase;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RenameCollectionController {

    private final RenameCollectionUseCase renameCollectionUseCase;

    RenameCollectionController(RenameCollectionUseCase renameCollectionUseCase) {
        this.renameCollectionUseCase = renameCollectionUseCase;
    }

    @PatchMapping("/api/v1/collections/{collectionId}/title")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void rename(@CurrentUser AuthUser user, @PathVariable long collectionId,
                @Valid @RequestBody RenameCollectionRequest request) {
        renameCollectionUseCase.rename(user.userId(), collectionId, request.title());
    }

    record RenameCollectionRequest(@NotBlank String title) {
    }
}
