package com.app.toaster.link.adapter.out.persistence;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface LinkJpaRepository extends JpaRepository<LinkJpaEntity, Long>, JpaSpecificationExecutor<LinkJpaEntity> {

    Optional<LinkJpaEntity> findByIdAndOwnerIdAndDeletedAtIsNull(Long id, Long ownerId);

    List<LinkJpaEntity> findAllByOwnerIdAndIdInAndDeletedAtIsNull(Long ownerId, Collection<Long> ids);

    Optional<LinkJpaEntity> findByOwnerIdAndActiveUrlHash(Long ownerId, String activeUrlHash);

    @Query("""
            select l from LinkJpaEntity l
            where l.ownerId = :ownerId
              and (l.updatedAt > :updatedAt or (l.updatedAt = :updatedAt and l.id > :id))
            order by l.updatedAt asc, l.id asc
            """)
    List<LinkJpaEntity> findChangedSince(Long ownerId, Instant updatedAt, Long id, Limit limit);

    @Query("""
            select new com.app.toaster.link.adapter.out.persistence.CountRow(
                null, count(l), sum(case when l.readAt is null then 1L else 0L end))
            from LinkJpaEntity l
            where l.ownerId = :ownerId and l.deletedAt is null
            """)
    CountRow countAll(Long ownerId);

    /**
     * 링크마다 소속을 찾는 NOT EXISTS 대신, 내 소속 전체를 한 번 읽어 빼는 NOT IN (link_id 는 NOT NULL 이라 안전).
     * 헤비 유저 측정: 87ms → 9ms.
     */
    @Query("""
            select new com.app.toaster.link.adapter.out.persistence.CountRow(
                null, count(l), sum(case when l.readAt is null then 1L else 0L end))
            from LinkJpaEntity l
            where l.ownerId = :ownerId and l.deletedAt is null
              and l.id not in (select lc.id.linkId from LinkCollectionJpaEntity lc where lc.ownerId = :ownerId)
            """)
    CountRow countUnassigned(Long ownerId);

    /**
     * l.ownerId = lc.ownerId 는 결과를 바꾸지 않지만, 이게 있어야 links 쪽도 내 링크 인덱스만 읽는다
     * (없으면 links 전체를 훑는 해시 조인). 헤비 유저 측정: 126ms → 12ms.
     */
    @Query("""
            select new com.app.toaster.link.adapter.out.persistence.CountRow(
                lc.id.collectionId, count(l), sum(case when l.readAt is null then 1L else 0L end))
            from LinkCollectionJpaEntity lc join LinkJpaEntity l on l.id = lc.id.linkId and l.ownerId = lc.ownerId
            where lc.ownerId = :ownerId and l.deletedAt is null
            group by lc.id.collectionId
            """)
    List<CountRow> countByCollection(Long ownerId);

    /**
     * 컬렉션 안의 링크 한 페이지. link_collections 인덱스 (owner_id, collection_id, link_id) 를 역순으로 걸어
     * 페이지 크기만큼만 links 를 읽는다. 링크를 지우면 소속도 지워지므로 소속 쪽에 톰스톤은 없다.
     * 헤비 유저 측정: 73ms → 1ms.
     */
    @Query("""
            select l from LinkCollectionJpaEntity lc join LinkJpaEntity l on l.id = lc.id.linkId
            where lc.ownerId = :ownerId and lc.id.collectionId = :collectionId and lc.id.linkId < :cursor
              and l.deletedAt is null
              and (:read is null or (:read = true and l.readAt is not null) or (:read = false and l.readAt is null))
            order by lc.id.linkId desc
            """)
    List<LinkJpaEntity> findPageInCollection(Long ownerId, Long collectionId, Long cursor, Boolean read, Limit limit);

    /**
     * 화면에 보이는 제목(직접 지은 제목, 없으면 미리보기 제목) 또는 URL 에 pattern 이 들어간 링크.
     * pattern 은 소문자이고 %, _, ! 를 '!' 로 이스케이프한 값이어야 한다.
     */
    @Query("""
            select l from LinkJpaEntity l left join LinkPreviewJpaEntity p on p.urlHash = l.activeUrlHash
            where l.ownerId = :ownerId and l.deletedAt is null and l.id < :cursor
              and (lower(coalesce(l.title, p.title)) like :pattern escape '!' or lower(l.url) like :pattern escape '!')
            order by l.id desc
            """)
    List<LinkJpaEntity> search(Long ownerId, String pattern, Long cursor, Limit limit);

    /**
     * from 이후에 저장한 수와 읽은 수 (지금 살아있는 링크 기준). 인덱스만으로 센다.
     */
    @Query("""
            select new com.app.toaster.link.adapter.out.persistence.WeeklyRow(
                sum(case when l.createdAt >= :from then 1L else 0L end),
                sum(case when l.readAt >= :from then 1L else 0L end))
            from LinkJpaEntity l
            where l.ownerId = :ownerId and l.deletedAt is null and (l.createdAt >= :from or l.readAt >= :from)
            """)
    WeeklyRow countSince(Long ownerId, Instant from);

    @Modifying
    @Query("update LinkJpaEntity l set l.updatedAt = :now where l.id in :ids")
    void touch(Collection<Long> ids, Instant now);

    @Modifying
    @Query("delete from LinkJpaEntity l where l.ownerId = :ownerId")
    void deleteAllByOwnerId(Long ownerId);
}
