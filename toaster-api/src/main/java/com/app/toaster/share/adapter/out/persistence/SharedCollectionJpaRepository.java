package com.app.toaster.share.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;

interface SharedCollectionJpaRepository extends JpaRepository<SharedCollectionJpaEntity, Long> {

    Optional<SharedCollectionJpaEntity> findByIdAndDeletedAtIsNull(Long id);

    List<SharedCollectionJpaEntity> findAllByIdInAndDeletedAtIsNull(Set<Long> ids);
}
