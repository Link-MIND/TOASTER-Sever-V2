package com.app.toaster.link.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * 조회는 엔티티가 아닌 값(id)으로만 한다 — 영속성 컨텍스트에 소속 엔티티가 남지 않게 해서
 * 일괄 삭제 후 같은 키로 다시 INSERT 할 때 충돌하지 않도록.
 */
interface LinkCollectionJpaRepository extends JpaRepository<LinkCollectionJpaEntity, LinkCollectionId> {

    @Query("select lc.id from LinkCollectionJpaEntity lc where lc.id.linkId in :linkIds")
    List<LinkCollectionId> findIdsByLinkIds(Collection<Long> linkIds);

    @Query("select lc.id.linkId from LinkCollectionJpaEntity lc where lc.ownerId = :ownerId and lc.id.collectionId = :collectionId")
    List<Long> findLinkIds(Long ownerId, Long collectionId);

    @Modifying
    @Query("delete from LinkCollectionJpaEntity lc where lc.id.linkId = :linkId and lc.id.collectionId in :collectionIds")
    void deleteByLinkIdAndCollectionIds(Long linkId, Set<Long> collectionIds);

    @Modifying
    @Query("delete from LinkCollectionJpaEntity lc where lc.ownerId = :ownerId and lc.id.collectionId = :collectionId")
    void deleteByCollection(Long ownerId, Long collectionId);

    @Modifying
    @Query("delete from LinkCollectionJpaEntity lc where lc.ownerId = :ownerId")
    void deleteAllByOwnerId(Long ownerId);
}
