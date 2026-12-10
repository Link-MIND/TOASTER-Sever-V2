package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.application.port.in.DeleteCollectionUseCase;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DeleteCollectionController {

    private final DeleteCollectionUseCase deleteCollectionUseCase;

    DeleteCollectionController(DeleteCollectionUseCase deleteCollectionUseCase) {
        this.deleteCollectionUseCase = deleteCollectionUseCase;
    }

    @DeleteMapping("/api/v1/collections/{collectionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@CurrentUser AuthUser user, @PathVariable long collectionId) {
        deleteCollectionUseCase.delete(user.userId(), collectionId);
    }
}
