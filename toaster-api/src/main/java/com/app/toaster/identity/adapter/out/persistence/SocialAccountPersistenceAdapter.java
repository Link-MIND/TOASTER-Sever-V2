package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.application.port.out.SocialAccountPort;
import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.SocialProvider;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class SocialAccountPersistenceAdapter implements SocialAccountPort {

    private final SocialAccountJpaRepository repository;

    SocialAccountPersistenceAdapter(SocialAccountJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<SocialAccount> findByProviderAndSubject(SocialProvider provider, String subject) {
        return repository.findByProviderAndSubject(provider, subject).map(SocialAccountJpaEntity::toDomain);
    }

    @Override
    public List<SocialAccount> findAllByUserId(long userId) {
        return repository.findAllByUserId(userId).stream().map(SocialAccountJpaEntity::toDomain).toList();
    }

    @Override
    public SocialAccount save(SocialAccount socialAccount) {
        return repository.save(SocialAccountJpaEntity.from(socialAccount)).toDomain();
    }

    @Override
    public void deleteAllByUserId(long userId) {
        repository.deleteAllByUserId(userId);
    }
}
