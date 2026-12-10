package com.app.toaster.share.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface SharedItemReadJpaRepository extends JpaRepository<SharedItemReadJpaEntity, SharedItemReadId> {

    @Query("""
            select new com.app.toaster.share.adapter.out.persistence.GroupCount(
                r.id.itemId, count(r), sum(case when r.id.userId = :userId then 1L else 0L end))
            from SharedItemReadJpaEntity r where r.id.itemId in :itemIds group by r.id.itemId
            """)
    List<GroupCount> readStats(Collection<Long> itemIds, Long userId);

    @Modifying
    @Query("delete from SharedItemReadJpaEntity r where r.id.userId = :userId")
    void deleteAllByUserId(Long userId);
}
