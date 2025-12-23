package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.share.application.port.out.InvitePort;
import com.app.toaster.share.domain.Invite;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class InvitePersistenceAdapter implements InvitePort {

    private final SharedInviteJpaRepository repository;

    InvitePersistenceAdapter(SharedInviteJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Invite> findByToken(String token) {
        return repository.findByToken(token).map(SharedInviteJpaEntity::toDomain);
    }

    @Override
    public Optional<Invite> findById(long inviteId) {
        return repository.findById(inviteId).map(SharedInviteJpaEntity::toDomain);
    }

    @Override
    public List<Invite> findActiveByCollection(long collectionId) {
        return repository.findAllByCollectionIdAndRevokedAtIsNullOrderByIdAsc(collectionId).stream()
                .map(SharedInviteJpaEntity::toDomain)
                .toList();
    }

    @Override
    public Invite save(Invite invite) {
        return repository.save(SharedInviteJpaEntity.from(invite)).toDomain();
    }

    @Override
    public void revokeAllActive(long collectionId, Instant now) {
        repository.revokeAllActive(collectionId, now);
    }
}
