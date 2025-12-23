package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.domain.Member;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class MemberPersistenceAdapter implements MemberPort {

    private final SharedMemberJpaRepository repository;

    MemberPersistenceAdapter(SharedMemberJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Member> find(long collectionId, long userId) {
        return repository.findById(new SharedMemberId(collectionId, userId)).map(SharedMemberJpaEntity::toDomain);
    }

    @Override
    public List<Member> findAllByCollection(long collectionId) {
        return repository.findAllByIdCollectionId(collectionId).stream().map(SharedMemberJpaEntity::toDomain).toList();
    }

    @Override
    public List<Member> findAllByUser(long userId) {
        return repository.findAllByIdUserId(userId).stream().map(SharedMemberJpaEntity::toDomain).toList();
    }

    @Override
    public int count(long collectionId) {
        return Math.toIntExact(repository.countByIdCollectionId(collectionId));
    }

    @Override
    public Map<Long, Integer> countByCollections(Set<Long> collectionIds) {
        return repository.countByCollections(collectionIds).stream()
                .collect(Collectors.toMap(GroupCount::key, row -> Math.toIntExact(row.count())));
    }

    @Override
    public Member save(Member member) {
        return repository.save(SharedMemberJpaEntity.from(member)).toDomain();
    }

    @Override
    public void delete(long collectionId, long userId) {
        repository.deleteById(new SharedMemberId(collectionId, userId));
    }

    @Override
    public void deleteAllByCollection(long collectionId) {
        repository.deleteAllByCollectionId(collectionId);
    }
}
