package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.DeleteSharedItemUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DeleteSharedItemController {

    private final DeleteSharedItemUseCase deleteSharedItemUseCase;

    DeleteSharedItemController(DeleteSharedItemUseCase deleteSharedItemUseCase) {
        this.deleteSharedItemUseCase = deleteSharedItemUseCase;
    }

    @DeleteMapping("/api/v1/shared-collections/{collectionId}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@CurrentUser AuthUser user, @PathVariable long collectionId, @PathVariable long itemId) {
        deleteSharedItemUseCase.delete(user.userId(), collectionId, itemId);
    }
}
