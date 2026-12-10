package com.app.toaster.identity.adapter.out.persistence;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {

    /** 하루 한 번 정리 작업에서만 쓴다 (인덱스 없이 seq scan, CLAUDE.md "데이터 정리") */
    @Query(value = """
            SELECT u.id FROM users u
            WHERE u.created_at < :createdBefore
              AND NOT EXISTS (SELECT 1 FROM social_accounts s WHERE s.user_id = u.id)
              AND NOT EXISTS (SELECT 1 FROM sessions se WHERE se.user_id = u.id)
            ORDER BY u.id
            LIMIT :limit
            """, nativeQuery = true)
    List<Long> findUnreachableGuestIds(@Param("createdBefore") Instant createdBefore, @Param("limit") int limit);
}
