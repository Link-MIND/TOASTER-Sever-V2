package com.app.toaster.share.adapter.out.persistence;

import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface SharedMemberJpaRepository extends JpaRepository<SharedMemberJpaEntity, SharedMemberId> {

    List<SharedMemberJpaEntity> findAllByIdCollectionId(Long collectionId);

    List<SharedMemberJpaEntity> findAllByIdUserId(Long userId);

    long countByIdCollectionId(Long collectionId);

    @Query("""
            select new com.app.toaster.share.adapter.out.persistence.GroupCount(m.id.collectionId, count(m), 0L)
            from SharedMemberJpaEntity m where m.id.collectionId in :collectionIds group by m.id.collectionId
            """)
    List<GroupCount> countByCollections(Set<Long> collectionIds);

    @Modifying
    @Query("delete from SharedMemberJpaEntity m where m.id.collectionId = :collectionId")
    void deleteAllByCollectionId(Long collectionId);
}
