package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.application.port.out.SessionPort;
import com.app.toaster.identity.domain.Session;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class SessionPersistenceAdapter implements SessionPort {

    private final SessionJpaRepository repository;

    SessionPersistenceAdapter(SessionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Session> findByRefreshTokenHash(String refreshTokenHash) {
        return repository.findByRefreshTokenHash(refreshTokenHash).map(SessionJpaEntity::toDomain);
    }

    @Override
    public Optional<Session> findByDeviceId(long deviceId) {
        return repository.findByDeviceId(deviceId).map(SessionJpaEntity::toDomain);
    }

    @Override
    public Session save(Session session) {
        return repository.save(SessionJpaEntity.from(session)).toDomain();
    }


    @Override
    public void deleteByDeviceId(long deviceId) {
        repository.deleteByDeviceId(deviceId);
    }

    @Override
    public void deleteAllByUserId(long userId) {
        repository.deleteAllByUserId(userId);
    }

    @Override
    public int deleteExpired(Instant now) {
        return repository.deleteExpired(now);
    }
}
