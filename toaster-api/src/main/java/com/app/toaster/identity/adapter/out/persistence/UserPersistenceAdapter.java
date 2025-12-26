package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class UserPersistenceAdapter implements UserPort {

    private final UserJpaRepository repository;

    UserPersistenceAdapter(UserJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<User> findById(long userId) {
        return repository.findById(userId).map(UserJpaEntity::toDomain);
    }

    @Override
    public List<User> findAllByIds(Set<Long> userIds) {
        return repository.findAllById(userIds).stream().map(UserJpaEntity::toDomain).toList();
    }

    @Override
    public User save(User user) {
        return repository.save(UserJpaEntity.from(user)).toDomain();
    }

    @Override
    public void deleteById(long userId) {
        repository.deleteById(userId);
    }

    @Override
    public List<Long> findUnreachableGuestIds(Instant createdBefore, int limit) {
        return repository.findUnreachableGuestIds(createdBefore, limit);
    }
}
