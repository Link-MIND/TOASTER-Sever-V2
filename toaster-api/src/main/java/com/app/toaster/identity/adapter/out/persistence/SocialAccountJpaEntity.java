package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.SocialProvider;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "social_accounts")
class SocialAccountJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    @Enumerated(EnumType.STRING)
    private SocialProvider provider;
    private String subject;
    private Instant createdAt;

    protected SocialAccountJpaEntity() {
    }

    static SocialAccountJpaEntity from(SocialAccount account) {
        SocialAccountJpaEntity entity = new SocialAccountJpaEntity();
        entity.id = account.id();
        entity.userId = account.userId();
        entity.provider = account.provider();
        entity.subject = account.subject();
        entity.createdAt = account.createdAt();
        return entity;
    }

    SocialAccount toDomain() {
        return new SocialAccount(id, userId, provider, subject, createdAt);
    }
}
