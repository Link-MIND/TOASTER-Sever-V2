package com.app.toaster.collection.adapter.out.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface CollectionJpaRepository extends JpaRepository<CollectionJpaEntity, Long> {

    Optional<CollectionJpaEntity> findByIdAndOwnerIdAndDeletedAtIsNull(Long id, Long ownerId);

    List<CollectionJpaEntity> findAllByOwnerIdAndDeletedAtIsNull(Long ownerId);

    @Query("select c.id from CollectionJpaEntity c where c.ownerId = :ownerId and c.deletedAt is null and c.id in :ids")
    Set<Long> findActiveIds(Long ownerId, Set<Long> ids);

    @Query("""
            select c from CollectionJpaEntity c
            where c.ownerId = :ownerId
              and (c.updatedAt > :updatedAt or (c.updatedAt = :updatedAt and c.id > :id))
            order by c.updatedAt asc, c.id asc
            """)
    List<CollectionJpaEntity> findChangedSince(Long ownerId, Instant updatedAt, Long id, Limit limit);

    @Modifying
    @Query("delete from CollectionJpaEntity c where c.ownerId = :ownerId")
    void deleteAllByOwnerId(Long ownerId);
}
