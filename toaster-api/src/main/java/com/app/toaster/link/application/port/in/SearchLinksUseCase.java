package com.app.toaster.link.application.port.in;

import java.util.List;

public interface SearchLinksUseCase {

    SearchResult search(SearchLinksQuery query);

    /**
     * @param keyword 앞뒤 공백을 뺀 1~100자
     * @param cursor  이전 페이지의 nextCursor. 첫 페이지는 null
     */
    record SearchLinksQuery(long ownerId, String keyword, Long cursor, int size) {
    }

    record SearchResult(List<LinkView> items, Long nextCursor) {
    }
}
