package com.app.toaster.legacy.application.service;

import com.app.toaster.collection.application.port.in.CreateCollectionUseCase;
import com.app.toaster.collection.application.port.in.DeleteCollectionUseCase;
import com.app.toaster.collection.application.port.in.GetCollectionsUseCase;
import com.app.toaster.collection.application.port.in.GetCollectionsUseCase.CollectionSort;
import com.app.toaster.collection.application.port.in.OpenCollectionUseCase;
import com.app.toaster.collection.application.port.in.RenameCollectionUseCase;
import com.app.toaster.collection.application.port.in.ReorderCollectionsUseCase;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.Count;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.LinkCounts;
import com.app.toaster.link.application.port.in.GetLinksUseCase.CollectionFilter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class LegacyCategoryService implements LegacyCategoryUseCase {

    /** 구 앱은 클립 상세에서 0 을 "전체" 로 쓴다 */
    private static final long ALL_LINKS = 0;

    private final CreateCollectionUseCase createCollectionUseCase;
    private final DeleteCollectionUseCase deleteCollectionUseCase;
    private final GetCollectionsUseCase getCollectionsUseCase;
    private final OpenCollectionUseCase openCollectionUseCase;
    private final RenameCollectionUseCase renameCollectionUseCase;
    private final ReorderCollectionsUseCase reorderCollectionsUseCase;
    private final GetLinkCountsUseCase getLinkCountsUseCase;
    private final LegacyLinkReader linkReader;

    LegacyCategoryService(CreateCollectionUseCase createCollectionUseCase, DeleteCollectionUseCase deleteCollectionUseCase,
                          GetCollectionsUseCase getCollectionsUseCase, OpenCollectionUseCase openCollectionUseCase,
                          RenameCollectionUseCase renameCollectionUseCase, ReorderCollectionsUseCase reorderCollectionsUseCase,
                          GetLinkCountsUseCase getLinkCountsUseCase, LegacyLinkReader linkReader) {
        this.createCollectionUseCase = createCollectionUseCase;
        this.deleteCollectionUseCase = deleteCollectionUseCase;
        this.getCollectionsUseCase = getCollectionsUseCase;
        this.openCollectionUseCase = openCollectionUseCase;
        this.renameCollectionUseCase = renameCollectionUseCase;
        this.reorderCollectionsUseCase = reorderCollectionsUseCase;
        this.getLinkCountsUseCase = getLinkCountsUseCase;
        this.linkReader = linkReader;
    }

    @Override
    public void create(long userId, String title) {
        createCollectionUseCase.create(userId, title);
    }

    @Override
    public void delete(long userId, List<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
        categoryIds.forEach(id -> deleteCollectionUseCase.delete(userId, id));
    }

    @Override
    public Categories all(long userId) {
        LinkCounts counts = getLinkCountsUseCase.getCounts(userId);
        return new Categories(counts.all().total(),
                LegacyCategories.of(getCollectionsUseCase.getCollections(userId, CollectionSort.MANUAL), counts));
    }

    @Override
    public CategoryLinks links(long userId, long categoryId, Filter filter) {
        LinkCounts counts = getLinkCountsUseCase.getCounts(userId);
        Boolean read = switch (filter) {
            case ALL -> null;
            case READ -> true;
            case UNREAD -> false;
        };
        if (categoryId == ALL_LINKS) {
            return new CategoryLinks(filtered(counts.all(), filter),
                    linkReader.toToasts(userId, linkReader.all(userId, read, new CollectionFilter.Any())));
        }
        openCollectionUseCase.open(userId, categoryId);   // 남의 것이거나 없으면 404, 있으면 "최근 열어본 순" 에 반영
        return new CategoryLinks(filtered(LegacyCategories.countOf(counts, categoryId), filter),
                linkReader.toToasts(userId, linkReader.all(userId, read, new CollectionFilter.In(categoryId))));
    }

    @Override
    public void move(long userId, long categoryId, int newPriority) {
        List<Long> order = new ArrayList<>(getCollectionsUseCase.getCollections(userId, CollectionSort.MANUAL).stream()
                .map(Collection::id)
                .toList());
        if (!order.remove(Long.valueOf(categoryId))) {
            // 남의 것이거나 없는 클립: 순서를 바꾸지 않고 v2 와 같은 404 를 낸다
            openCollectionUseCase.open(userId, categoryId);
            return;
        }
        order.add(Math.clamp(newPriority - 1L, 0, order.size()), categoryId);
        reorderCollectionsUseCase.reorder(userId, order);
    }

    @Override
    public void rename(long userId, long categoryId, String title) {
        renameCollectionUseCase.rename(userId, categoryId, title);
    }

    @Override
    public Duplicated checkDuplicated(long userId, String title) {
        String wanted = title == null ? "" : title.strip();
        return new Duplicated(getCollectionsUseCase.getCollections(userId, CollectionSort.MANUAL).stream()
                .anyMatch(c -> c.title().equals(wanted)));
    }

    private static long filtered(Count count, Filter filter) {
        return switch (filter) {
            case ALL -> count.total();
            case READ -> count.total() - count.unread();
            case UNREAD -> count.unread();
        };
    }
}
