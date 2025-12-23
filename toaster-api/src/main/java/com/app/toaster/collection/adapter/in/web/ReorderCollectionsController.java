package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.application.port.in.ReorderCollectionsUseCase;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ReorderCollectionsController {

    private final ReorderCollectionsUseCase reorderCollectionsUseCase;

    ReorderCollectionsController(ReorderCollectionsUseCase reorderCollectionsUseCase) {
        this.reorderCollectionsUseCase = reorderCollectionsUseCase;
    }

    @PutMapping("/api/v1/collections/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reorder(@CurrentUser AuthUser user, @Valid @RequestBody ReorderCollectionsRequest request) {
        reorderCollectionsUseCase.reorder(user.userId(), request.collectionIds());
    }

    record ReorderCollectionsRequest(@NotNull List<@NotNull Long> collectionIds) {
    }
}
