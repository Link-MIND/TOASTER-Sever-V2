package com.app.toaster.legacy.application.service;

import com.app.toaster.collection.application.port.in.GetCollectionsUseCase;
import com.app.toaster.collection.application.port.in.GetCollectionsUseCase.CollectionSort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.legacy.application.port.in.LegacyToast;
import com.app.toaster.link.application.port.in.GetLinksUseCase;
import com.app.toaster.link.application.port.in.GetLinksUseCase.CollectionFilter;
import com.app.toaster.link.application.port.in.GetLinksUseCase.GetLinksQuery;
import com.app.toaster.link.application.port.in.GetLinksUseCase.LinkPage;
import com.app.toaster.link.application.port.in.LinkView;
import com.app.toaster.link.application.port.in.SearchLinksUseCase;
import com.app.toaster.link.application.port.in.SearchLinksUseCase.SearchLinksQuery;
import com.app.toaster.link.application.port.in.SearchLinksUseCase.SearchResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * 구 앱은 목록을 페이지 없이 한 번에 받는다. v2 의 커서 페이지를 끝까지 넘겨 모은다.
 */
@Component
class LegacyLinkReader {

    private static final int PAGE_SIZE = 100;

    private final GetLinksUseCase getLinksUseCase;
    private final SearchLinksUseCase searchLinksUseCase;
    private final GetCollectionsUseCase getCollectionsUseCase;
    private final LegacyProperties.DefaultImages defaultImages;

    LegacyLinkReader(GetLinksUseCase getLinksUseCase, SearchLinksUseCase searchLinksUseCase,
                     GetCollectionsUseCase getCollectionsUseCase, LegacyProperties properties) {
        this.getLinksUseCase = getLinksUseCase;
        this.searchLinksUseCase = searchLinksUseCase;
        this.getCollectionsUseCase = getCollectionsUseCase;
        this.defaultImages = properties.defaultImages();
    }

    List<LinkView> all(long userId, Boolean read, CollectionFilter collection) {
        List<LinkView> all = new ArrayList<>();
        Long cursor = null;
        do {
            LinkPage page = getLinksUseCase.getLinks(new GetLinksQuery(userId, cursor, PAGE_SIZE, read, collection));
            all.addAll(page.items());
            cursor = page.nextCursor();
        } while (cursor != null);
        return all;
    }

    List<LinkView> recent(long userId, int size) {
        return getLinksUseCase.getLinks(new GetLinksQuery(userId, null, size, null, new CollectionFilter.Any())).items();
    }

    List<LinkView> search(long userId, String keyword) {
        List<LinkView> all = new ArrayList<>();
        Long cursor = null;
        do {
            SearchResult page = searchLinksUseCase.search(new SearchLinksQuery(userId, keyword, cursor, PAGE_SIZE));
            all.addAll(page.items());
            cursor = page.nextCursor();
        } while (cursor != null);
        return all;
    }

    List<LegacyToast> toToasts(long userId, List<LinkView> views) {
        if (views.isEmpty()) {
            return List.of();
        }
        Map<Long, Collection> collections = getCollectionsUseCase.getCollections(userId, CollectionSort.MANUAL).stream()
                .collect(Collectors.toMap(Collection::id, Function.identity()));
        return views.stream().map(view -> toToast(view, collections)).toList();
    }

    private LegacyToast toToast(LinkView view, Map<Long, Collection> collections) {
        String categoryTitle = view.link().collectionIds().stream()
                .map(collections::get)
                .filter(Objects::nonNull)
                .min(Collection.BY_SORT_ORDER)
                .map(Collection::title)
                .orElse(null);
        return new LegacyToast(
                view.link().id(),
                view.displayTitle(),
                view.link().url().value(),
                view.link().isRead(),
                categoryTitle,
                defaultImages.thumbnailOr(view.preview() == null ? null : view.preview().imageUrl()));
    }
}
