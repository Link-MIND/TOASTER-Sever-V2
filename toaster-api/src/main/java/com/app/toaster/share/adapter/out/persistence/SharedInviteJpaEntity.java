package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.MemberRole;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "shared_invites")
class SharedInviteJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long collectionId;
    private String token;
    @Enumerated(EnumType.STRING)
    private MemberRole role;
    private Long createdBy;
    private Instant createdAt;
    private Instant expiresAt;
    private Instant revokedAt;

    protected SharedInviteJpaEntity() {
    }

    static SharedInviteJpaEntity from(Invite invite) {
        SharedInviteJpaEntity entity = new SharedInviteJpaEntity();
        entity.id = invite.id();
        entity.collectionId = invite.collectionId();
        entity.token = invite.token();
        entity.role = invite.role();
        entity.createdBy = invite.createdBy();
        entity.createdAt = invite.createdAt();
        entity.expiresAt = invite.expiresAt();
        entity.revokedAt = invite.revokedAt();
        return entity;
    }

    Invite toDomain() {
        return new Invite(id, collectionId, token, role, createdBy, createdAt, expiresAt, revokedAt);
    }
}
