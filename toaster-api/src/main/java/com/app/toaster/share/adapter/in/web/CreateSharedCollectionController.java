package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.adapter.in.web.ShareResponses.SharedCollectionResponse;
import com.app.toaster.share.application.port.in.CreateSharedCollectionUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CreateSharedCollectionController {

    private final CreateSharedCollectionUseCase createSharedCollectionUseCase;

    CreateSharedCollectionController(CreateSharedCollectionUseCase createSharedCollectionUseCase) {
        this.createSharedCollectionUseCase = createSharedCollectionUseCase;
    }

    @PostMapping("/api/v1/shared-collections")
    @ResponseStatus(HttpStatus.CREATED)
    SharedCollectionResponse create(@CurrentUser AuthUser user, @Valid @RequestBody CreateRequest request) {
        return SharedCollectionResponse.from(createSharedCollectionUseCase.create(user.userId(), request.title()));
    }

    record CreateRequest(@NotBlank String title) {
    }
}
