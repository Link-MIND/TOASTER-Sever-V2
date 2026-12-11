package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.ImportSharedItemsUseCase;
import com.app.toaster.share.application.port.in.ImportSharedItemsUseCase.ImportResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 내 개인 링크(컬렉션에 담긴 것 등)를 공용 컬렉션에 복사해 넣기. 개인 링크는 그대로 남는다.
 */
@RestController
class ImportSharedItemsController {

    private final ImportSharedItemsUseCase importSharedItemsUseCase;

    ImportSharedItemsController(ImportSharedItemsUseCase importSharedItemsUseCase) {
        this.importSharedItemsUseCase = importSharedItemsUseCase;
    }

    @PostMapping("/api/v1/shared-collections/{collectionId}/items/import")
    ImportResult importLinks(@CurrentUser AuthUser user, @PathVariable long collectionId,
                             @Valid @RequestBody ImportRequest request) {
        return importSharedItemsUseCase.importLinks(user.userId(), collectionId, request.linkIds());
    }

    record ImportRequest(@NotEmpty @Size(max = ImportSharedItemsUseCase.MAX_LINKS_PER_REQUEST) List<@NotNull Long> linkIds) {
    }
}
