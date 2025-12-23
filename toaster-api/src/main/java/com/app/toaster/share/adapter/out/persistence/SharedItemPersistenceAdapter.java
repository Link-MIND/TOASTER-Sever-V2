package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.domain.SharedItem;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;

@Component
class SharedItemPersistenceAdapter implements SharedItemPort {

    private final SharedItemJpaRepository repository;
    private final SharedItemReadJpaRepository readRepository;

    SharedItemPersistenceAdapter(SharedItemJpaRepository repository, SharedItemReadJpaRepository readRepository) {
        this.repository = repository;
        this.readRepository = readRepository;
    }

    @Override
    public Optional<SharedItem> findActive(long collectionId, long itemId) {
        return repository.findByIdAndCollectionIdAndDeletedAtIsNull(itemId, collectionId).map(SharedItemJpaEntity::toDomain);
    }

    @Override
    public Optional<SharedItem> findActiveByUrlHash(long collectionId, String urlHash) {
        return repository.findByCollectionIdAndActiveUrlHash(collectionId, urlHash).map(SharedItemJpaEntity::toDomain);
    }

    @Override
    public long countActive(long collectionId) {
        return repository.countByCollectionIdAndDeletedAtIsNull(collectionId);
    }

    @Override
    public List<SharedItem> findPage(long collectionId, Long cursor, int size, boolean burnt, Instant now) {
        long before = cursor == null ? Long.MAX_VALUE : cursor;
        List<SharedItemJpaEntity> page = burnt
                ? repository.findBurnt(collectionId, before, now, Limit.of(size))
                : repository.findFresh(collectionId, before, now, Limit.of(size));
        return page.stream().map(SharedItemJpaEntity::toDomain).toList();
    }

    @Override
    public List<SharedItem> findChangedSince(long collectionId, SyncCursor since, int size) {
        return repository.findChangedSince(collectionId, since.updatedAt(), since.id(), Limit.of(size)).stream()
                .map(SharedItemJpaEntity::toDomain)
                .toList();
    }

    @Override
    public SharedItem save(SharedItem item) {
        return repository.save(SharedItemJpaEntity.from(item)).toDomain();
    }

    @Override
    public Map<Long, ReadStat> readStats(Collection<Long> itemIds, long userId) {
        if (itemIds.isEmpty()) {
            return Map.of();
        }
        return readRepository.readStats(itemIds, userId).stream()
                .collect(Collectors.toMap(GroupCount::key, row -> new ReadStat(row.count(), row.mine() > 0)));
    }

    @Override
    public void recordRead(long itemId, long userId, Instant now) {
        if (!readRepository.existsById(new SharedItemReadId(itemId, userId))) {
            readRepository.save(new SharedItemReadJpaEntity(itemId, userId, now));
        }
    }

    @Override
    public void forgetUser(long userId, Instant now) {
        repository.anonymize(userId, now);
        readRepository.deleteAllByUserId(userId);
    }
}
