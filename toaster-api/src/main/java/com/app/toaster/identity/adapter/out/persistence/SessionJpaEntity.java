package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.domain.Session;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "sessions")
class SessionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long deviceId;
    private String refreshTokenHash;
    private Instant expiresAt;

    protected SessionJpaEntity() {
    }

    static SessionJpaEntity from(Session session) {
        SessionJpaEntity entity = new SessionJpaEntity();
        entity.id = session.id();
        entity.userId = session.userId();
        entity.deviceId = session.deviceId();
        entity.refreshTokenHash = session.refreshTokenHash();
        entity.expiresAt = session.expiresAt();
        return entity;
    }

    Session toDomain() {
        return new Session(id, userId, deviceId, refreshTokenHash, expiresAt);
    }
}
