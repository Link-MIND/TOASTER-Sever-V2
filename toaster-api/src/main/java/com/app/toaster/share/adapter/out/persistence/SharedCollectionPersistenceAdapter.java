package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.share.application.port.out.SharedCollectionPort;
import com.app.toaster.share.domain.SharedCollection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class SharedCollectionPersistenceAdapter implements SharedCollectionPort {

    private final SharedCollectionJpaRepository repository;

    SharedCollectionPersistenceAdapter(SharedCollectionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<SharedCollection> findActive(long collectionId) {
        return repository.findByIdAndDeletedAtIsNull(collectionId).map(SharedCollectionJpaEntity::toDomain);
    }

    @Override
    public List<SharedCollection> findAllActiveByIds(Set<Long> collectionIds) {
        return repository.findAllByIdInAndDeletedAtIsNull(collectionIds).stream()
                .map(SharedCollectionJpaEntity::toDomain)
                .toList();
    }

    @Override
    public SharedCollection save(SharedCollection collection) {
        return repository.save(SharedCollectionJpaEntity.from(collection)).toDomain();
    }
}
