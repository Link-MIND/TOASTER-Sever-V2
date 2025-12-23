package com.app.toaster.identity.adapter.out.persistence;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface SessionJpaRepository extends JpaRepository<SessionJpaEntity, Long> {

    Optional<SessionJpaEntity> findByRefreshTokenHash(String refreshTokenHash);

    Optional<SessionJpaEntity> findByDeviceId(Long deviceId);

    @Modifying
    @Query("delete from SessionJpaEntity s where s.deviceId = :deviceId")
    void deleteByDeviceId(Long deviceId);

    @Modifying
    @Query("delete from SessionJpaEntity s where s.userId = :userId")
    void deleteAllByUserId(Long userId);

    @Modifying
    @Query("delete from SessionJpaEntity s where s.expiresAt <= :now")
    int deleteExpired(Instant now);
}
