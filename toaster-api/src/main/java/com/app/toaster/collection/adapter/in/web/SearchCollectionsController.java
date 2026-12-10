package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.application.port.in.SearchCollectionsUseCase;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 컬렉션 검색. 링크 검색(GET /api/v1/links/search)과 함께 홈 검색 화면을 채운다.
 */
@RestController
class SearchCollectionsController {

    private final SearchCollectionsUseCase searchCollectionsUseCase;

    SearchCollectionsController(SearchCollectionsUseCase searchCollectionsUseCase) {
        this.searchCollectionsUseCase = searchCollectionsUseCase;
    }

    @GetMapping("/api/v1/collections/search")
    CollectionsResponse search(@CurrentUser AuthUser user, @RequestParam String q) {
        return new CollectionsResponse(searchCollectionsUseCase.search(user.userId(), q).stream()
                .map(CollectionResponse::from)
                .toList());
    }

    record CollectionsResponse(List<CollectionResponse> items) {
    }
}
