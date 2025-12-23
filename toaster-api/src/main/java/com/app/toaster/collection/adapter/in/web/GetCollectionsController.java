package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.application.port.in.GetCollectionsUseCase;
import com.app.toaster.collection.application.port.in.GetCollectionsUseCase.CollectionSort;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 링크 수는 여기 담지 않는다. 클라이언트가 GET /api/v1/links/counts 와 합쳐서 보여준다.
 */
@RestController
class GetCollectionsController {

    private final GetCollectionsUseCase getCollectionsUseCase;

    GetCollectionsController(GetCollectionsUseCase getCollectionsUseCase) {
        this.getCollectionsUseCase = getCollectionsUseCase;
    }

    @GetMapping("/api/v1/collections")
    CollectionsResponse getCollections(@CurrentUser AuthUser user,
                                       @RequestParam(defaultValue = "MANUAL") CollectionSort sort) {
        return new CollectionsResponse(getCollectionsUseCase.getCollections(user.userId(), sort).stream()
                .map(CollectionResponse::from)
                .toList());
    }

    record CollectionsResponse(List<CollectionResponse> items) {
    }
}
