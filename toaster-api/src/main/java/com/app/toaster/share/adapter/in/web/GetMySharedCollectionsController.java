package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.adapter.in.web.ShareResponses.SharedCollectionResponse;
import com.app.toaster.share.application.port.in.GetMySharedCollectionsUseCase;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetMySharedCollectionsController {

    private final GetMySharedCollectionsUseCase getMySharedCollectionsUseCase;

    GetMySharedCollectionsController(GetMySharedCollectionsUseCase getMySharedCollectionsUseCase) {
        this.getMySharedCollectionsUseCase = getMySharedCollectionsUseCase;
    }

    @GetMapping("/api/v1/shared-collections")
    SharedCollectionsResponse getMine(@CurrentUser AuthUser user) {
        return new SharedCollectionsResponse(getMySharedCollectionsUseCase.getMine(user.userId()).stream()
                .map(SharedCollectionResponse::from)
                .toList());
    }

    record SharedCollectionsResponse(List<SharedCollectionResponse> items) {
    }
}
