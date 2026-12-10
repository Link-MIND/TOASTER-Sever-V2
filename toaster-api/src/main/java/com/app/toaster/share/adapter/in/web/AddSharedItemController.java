package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.adapter.in.web.ShareResponses.SharedItemResponse;
import com.app.toaster.share.application.port.in.AddSharedItemUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AddSharedItemController {

    private final AddSharedItemUseCase addSharedItemUseCase;

    AddSharedItemController(AddSharedItemUseCase addSharedItemUseCase) {
        this.addSharedItemUseCase = addSharedItemUseCase;
    }

    @PostMapping("/api/v1/shared-collections/{collectionId}/items")
    SharedItemResponse add(@CurrentUser AuthUser user, @PathVariable long collectionId,
                           @Valid @RequestBody AddItemRequest request) {
        return SharedItemResponse.from(
                addSharedItemUseCase.add(user.userId(), collectionId, request.url(), request.title()));
    }

    record AddItemRequest(@NotBlank @Size(max = 2048) String url, @Size(max = 200) String title) {
    }
}
