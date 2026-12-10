package com.app.toaster.share.adapter.out.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface SharedItemJpaRepository extends JpaRepository<SharedItemJpaEntity, Long> {

    Optional<SharedItemJpaEntity> findByIdAndCollectionIdAndDeletedAtIsNull(Long id, Long collectionId);

    Optional<SharedItemJpaEntity> findByCollectionIdAndActiveUrlHash(Long collectionId, String activeUrlHash);

    long countByCollectionIdAndDeletedAtIsNull(Long collectionId);

    /** 살아있는 토스트: 누군가 읽었거나 아직 탈 시간이 안 됨 */
    @Query("""
            select i from SharedItemJpaEntity i
            where i.collectionId = :collectionId and i.deletedAt is null and i.id < :cursor
              and (i.firstReadAt is not null or i.burnsAt > :now)
            order by i.id desc
            """)
    List<SharedItemJpaEntity> findFresh(Long collectionId, Long cursor, Instant now, Limit limit);

    /** 탄 토스트: 아무도 안 읽은 채 burnsAt 이 지남 */
    @Query("""
            select i from SharedItemJpaEntity i
            where i.collectionId = :collectionId and i.deletedAt is null and i.id < :cursor
              and i.firstReadAt is null and i.burnsAt <= :now
            order by i.id desc
            """)
    List<SharedItemJpaEntity> findBurnt(Long collectionId, Long cursor, Instant now, Limit limit);

    @Query("""
            select i from SharedItemJpaEntity i
            where i.collectionId = :collectionId
              and (i.updatedAt > :updatedAt or (i.updatedAt = :updatedAt and i.id > :id))
            order by i.updatedAt asc, i.id asc
            """)
    List<SharedItemJpaEntity> findChangedSince(Long collectionId, Instant updatedAt, Long id, Limit limit);

    @Modifying
    @Query("update SharedItemJpaEntity i set i.addedBy = null, i.updatedAt = :now where i.addedBy = :userId")
    void anonymize(Long userId, Instant now);
}
