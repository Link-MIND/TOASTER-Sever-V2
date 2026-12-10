package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.application.port.in.CreateCollectionUseCase;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CreateCollectionController {

    private final CreateCollectionUseCase createCollectionUseCase;

    CreateCollectionController(CreateCollectionUseCase createCollectionUseCase) {
        this.createCollectionUseCase = createCollectionUseCase;
    }

    @PostMapping("/api/v1/collections")
    @ResponseStatus(HttpStatus.CREATED)
    CollectionResponse create(@CurrentUser AuthUser user, @Valid @RequestBody CreateCollectionRequest request) {
        return CollectionResponse.from(createCollectionUseCase.create(user.userId(), request.title()));
    }

    record CreateCollectionRequest(@NotBlank String title) {
    }
}
