package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.SearchLinksUseCase;
import com.app.toaster.link.application.port.in.SearchLinksUseCase.SearchLinksQuery;
import com.app.toaster.link.application.port.in.SearchLinksUseCase.SearchResult;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 링크 검색. 컬렉션 검색(GET /api/v1/collections/search)과 함께 홈 검색 화면을 채운다.
 */
@RestController
class SearchLinksController {

    private final SearchLinksUseCase searchLinksUseCase;

    SearchLinksController(SearchLinksUseCase searchLinksUseCase) {
        this.searchLinksUseCase = searchLinksUseCase;
    }

    /**
     * @param q 제목(직접 지은 것, 없으면 미리보기 제목)이나 URL 에 들어간 글자. 대소문자 무시
     */
    @GetMapping("/api/v1/links/search")
    SearchLinksResponse search(@CurrentUser AuthUser user,
                               @RequestParam String q,
                               @RequestParam(required = false) Long cursor,
                               @RequestParam(defaultValue = "20") int size) {
        SearchResult result = searchLinksUseCase.search(new SearchLinksQuery(user.userId(), q, cursor, size));
        return new SearchLinksResponse(result.items().stream().map(LinkResponse::from).toList(), result.nextCursor());
    }

    record SearchLinksResponse(List<LinkResponse> items, Long nextCursor) {
    }
}
