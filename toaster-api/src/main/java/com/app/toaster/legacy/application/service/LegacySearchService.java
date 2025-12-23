package com.app.toaster.legacy.application.service;

import com.app.toaster.collection.application.port.in.SearchCollectionsUseCase;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.legacy.application.port.in.LegacySearchUseCase;
import com.app.toaster.legacy.application.port.in.LegacyToast;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
class LegacySearchService implements LegacySearchUseCase {

    /** v2 컬렉션 제목 최대 길이. 이보다 긴 검색어는 클립에 걸릴 수 없다 */
    private static final int COLLECTION_TITLE_MAX = 30;
    /** v2 링크 검색어 최대 길이 */
    private static final int KEYWORD_MAX = 100;

    private final LegacyLinkReader linkReader;
    private final SearchCollectionsUseCase searchCollectionsUseCase;
    private final GetLinkCountsUseCase getLinkCountsUseCase;

    LegacySearchService(LegacyLinkReader linkReader, SearchCollectionsUseCase searchCollectionsUseCase,
                        GetLinkCountsUseCase getLinkCountsUseCase) {
        this.linkReader = linkReader;
        this.searchCollectionsUseCase = searchCollectionsUseCase;
        this.getLinkCountsUseCase = getLinkCountsUseCase;
    }

    @Override
    public Optional<SearchResult> search(long userId, String query) {
        String keyword = query == null ? "" : query.strip();
        if (keyword.isEmpty() || keyword.length() > KEYWORD_MAX) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
        List<LegacyToast> toasts = linkReader.toToasts(userId, linkReader.search(userId, keyword));
        List<Collection> collections = keyword.length() > COLLECTION_TITLE_MAX ? List.of()
                : searchCollectionsUseCase.search(userId, keyword);
        if (toasts.isEmpty() && collections.isEmpty()) {
            return Optional.empty();
        }
        Map<Long, Long> totals = LegacyCategories.totals(getLinkCountsUseCase.getCounts(userId));
        return Optional.of(new SearchResult(keyword, toasts, collections.stream()
                .map(c -> new FoundCategory(c.id(), c.title(), totals.getOrDefault(c.id(), 0L)))
                .toList()));
    }
}
