package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.DeleteSharedCollectionUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DeleteSharedCollectionController {

    private final DeleteSharedCollectionUseCase deleteSharedCollectionUseCase;

    DeleteSharedCollectionController(DeleteSharedCollectionUseCase deleteSharedCollectionUseCase) {
        this.deleteSharedCollectionUseCase = deleteSharedCollectionUseCase;
    }

    @DeleteMapping("/api/v1/shared-collections/{collectionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@CurrentUser AuthUser user, @PathVariable long collectionId) {
        deleteSharedCollectionUseCase.delete(user.userId(), collectionId);
    }
}
