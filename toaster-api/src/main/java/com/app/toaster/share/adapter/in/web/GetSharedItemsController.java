package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.adapter.in.web.ShareResponses.SharedItemResponse;
import com.app.toaster.share.application.port.in.GetSharedItemsUseCase;
import com.app.toaster.share.application.port.in.GetSharedItemsUseCase.SharedItemPage;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetSharedItemsController {

    private final GetSharedItemsUseCase getSharedItemsUseCase;

    GetSharedItemsController(GetSharedItemsUseCase getSharedItemsUseCase) {
        this.getSharedItemsUseCase = getSharedItemsUseCase;
    }

    /**
     * @param burnt true 면 탄 토스트 보관함
     */
    @GetMapping("/api/v1/shared-collections/{collectionId}/items")
    SharedItemPageResponse getItems(@CurrentUser AuthUser user, @PathVariable long collectionId,
                                    @RequestParam(required = false) Long cursor,
                                    @RequestParam(defaultValue = "20") int size,
                                    @RequestParam(defaultValue = "false") boolean burnt) {
        SharedItemPage page = getSharedItemsUseCase.getItems(user.userId(), collectionId, cursor, size, burnt);
        return new SharedItemPageResponse(page.items().stream().map(SharedItemResponse::from).toList(), page.nextCursor());
    }

    record SharedItemPageResponse(List<SharedItemResponse> items, Long nextCursor) {
    }
}
