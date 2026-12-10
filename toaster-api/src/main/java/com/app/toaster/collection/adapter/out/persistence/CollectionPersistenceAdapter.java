package com.app.toaster.collection.adapter.out.persistence;

import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.common.sync.SyncCursor;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;

@Component
class CollectionPersistenceAdapter implements CollectionPort {

    private final CollectionJpaRepository repository;

    CollectionPersistenceAdapter(CollectionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Collection> findActive(long ownerId, long collectionId) {
        return repository.findByIdAndOwnerIdAndDeletedAtIsNull(collectionId, ownerId).map(CollectionJpaEntity::toDomain);
    }

    @Override
    public List<Collection> findAllActive(long ownerId) {
        return repository.findAllByOwnerIdAndDeletedAtIsNull(ownerId).stream().map(CollectionJpaEntity::toDomain).toList();
    }

    @Override
    public Set<Long> findActiveIds(long ownerId, Set<Long> ids) {
        return repository.findActiveIds(ownerId, ids);
    }

    @Override
    public List<Collection> findChangedSince(long ownerId, SyncCursor since, int size) {
        return repository.findChangedSince(ownerId, since.updatedAt(), since.id(), Limit.of(size)).stream()
                .map(CollectionJpaEntity::toDomain)
                .toList();
    }

    @Override
    public Collection save(Collection collection) {
        return repository.save(CollectionJpaEntity.from(collection)).toDomain();
    }

    @Override
    public void deleteAllByOwnerId(long ownerId) {
        repository.deleteAllByOwnerId(ownerId);
    }
}
