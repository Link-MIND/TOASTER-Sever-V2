package com.app.toaster.legacy.application.service;

import com.app.toaster.collection.domain.Collection;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.LegacyCategory;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.CollectionCount;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.Count;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.LinkCounts;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * v2 컬렉션 + 개수 → 구 앱의 클립 한 줄.
 */
final class LegacyCategories {

    private LegacyCategories() {
    }

    static List<LegacyCategory> of(List<Collection> collections, LinkCounts counts) {
        Map<Long, Long> totals = totals(counts);
        return collections.stream()
                .map(c -> new LegacyCategory(c.id(), c.title(), totals.getOrDefault(c.id(), 0L)))
                .toList();
    }

    static Map<Long, Long> totals(LinkCounts counts) {
        return counts.collections().stream()
                .collect(Collectors.toMap(CollectionCount::collectionId, cc -> cc.count().total()));
    }

    static Count countOf(LinkCounts counts, long collectionId) {
        return counts.collections().stream()
                .filter(cc -> cc.collectionId() == collectionId)
                .map(CollectionCount::count)
                .findFirst()
                .orElse(new Count(0, 0));
    }
}
