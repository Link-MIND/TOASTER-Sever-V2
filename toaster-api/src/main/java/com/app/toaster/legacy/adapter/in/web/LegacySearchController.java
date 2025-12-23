package com.app.toaster.legacy.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.legacy.application.port.in.LegacySearchUseCase;
import com.app.toaster.legacy.application.port.in.LegacySearchUseCase.SearchResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LegacySearchController {

    private final LegacySearchUseCase legacySearchUseCase;

    LegacySearchController(LegacySearchUseCase legacySearchUseCase) {
        this.legacySearchUseCase = legacySearchUseCase;
    }

    /**
     * 결과가 없으면 레거시처럼 HTTP 200 에 본문 code 204, data null.
     */
    @GetMapping("/main/search")
    LegacyResponse<SearchResult> search(@CurrentUser AuthUser user, @RequestParam("query") String query) {
        return legacySearchUseCase.search(user.userId(), query)
                .map(result -> LegacyResponse.ok("검색 성공", result))
                .orElseGet(() -> new LegacyResponse<>(204, "검색에 성공했지만 조회된 내용이 없습니다.", null));
    }
}
