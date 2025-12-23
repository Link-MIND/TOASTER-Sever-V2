package com.app.toaster.share.adapter.out.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface SharedInviteJpaRepository extends JpaRepository<SharedInviteJpaEntity, Long> {

    Optional<SharedInviteJpaEntity> findByToken(String token);

    List<SharedInviteJpaEntity> findAllByCollectionIdAndRevokedAtIsNullOrderByIdAsc(Long collectionId);

    @Modifying
    @Query("update SharedInviteJpaEntity i set i.revokedAt = :now where i.collectionId = :collectionId and i.revokedAt is null")
    void revokeAllActive(Long collectionId, Instant now);
}
