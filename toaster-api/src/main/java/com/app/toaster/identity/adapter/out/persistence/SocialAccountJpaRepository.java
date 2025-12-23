package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.domain.SocialProvider;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface SocialAccountJpaRepository extends JpaRepository<SocialAccountJpaEntity, Long> {

    Optional<SocialAccountJpaEntity> findByProviderAndSubject(SocialProvider provider, String subject);

    List<SocialAccountJpaEntity> findAllByUserId(Long userId);

    @Modifying
    @Query("delete from SocialAccountJpaEntity s where s.userId = :userId")
    void deleteAllByUserId(Long userId);
}
