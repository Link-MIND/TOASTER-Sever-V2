package com.app.toaster.link.adapter.out.persistence;

import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.CollectionCount;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.Count;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.LinkCounts;
import com.app.toaster.link.application.port.in.GetLinksUseCase.CollectionFilter;
import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase.SavedAndRead;
import com.app.toaster.link.domain.Link;
import com.app.toaster.link.application.port.out.LinkPort;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
class LinkPersistenceAdapter implements LinkPort {

    private final LinkJpaRepository repository;
    private final LinkCollectionJpaRepository membershipRepository;

    LinkPersistenceAdapter(LinkJpaRepository repository, LinkCollectionJpaRepository membershipRepository) {
        this.repository = repository;
        this.membershipRepository = membershipRepository;
    }

    @Override
    public Optional<Link> findActive(long ownerId, long linkId) {
        return repository.findByIdAndOwnerIdAndDeletedAtIsNull(linkId, ownerId).map(this::toDomain);
    }

    @Override
    public List<Link> findActiveByIds(long ownerId, Collection<Long> ids) {
        return toDomain(repository.findAllByOwnerIdAndIdInAndDeletedAtIsNull(ownerId, ids));
    }

    @Override
    public Optional<Link> findActiveByUrlHash(long ownerId, String urlHash) {
        return repository.findByOwnerIdAndActiveUrlHash(ownerId, urlHash).map(this::toDomain);
    }

    @Override
    public List<Link> findActivePage(long ownerId, Long cursor, int size, Boolean read, CollectionFilter collection) {
        if (collection instanceof CollectionFilter.In(long collectionId)) {
            return toDomain(repository.findPageInCollection(
                    ownerId, collectionId, cursor == null ? Long.MAX_VALUE : cursor, read, Limit.of(size)));
        }
        Specification<LinkJpaEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("ownerId"), ownerId));
            predicates.add(cb.isNull(root.get("deletedAt")));
            if (cursor != null) {
                predicates.add(cb.lessThan(root.get("id"), cursor));
            }
            if (read != null) {
                predicates.add(read ? cb.isNotNull(root.get("readAt")) : cb.isNull(root.get("readAt")));
            }
            if (collection instanceof CollectionFilter.Unassigned) {
                predicates.add(cb.not(cb.exists(membership(root, query, cb))));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        List<LinkJpaEntity> page = repository.findBy(spec, q -> q.sortBy(Sort.by(Sort.Direction.DESC, "id"))
                .limit(size)
                .all());
        return toDomain(page);
    }

    /**
     * 이 링크가 담긴 컬렉션이 하나라도 있는지. 미분류 목록은 id 역순으로 걸으며 PK 로 확인하는 게 가장 빠르다.
     */
    private static Subquery<Long> membership(Root<LinkJpaEntity> link, CriteriaQuery<?> query, CriteriaBuilder cb) {
        Subquery<Long> sub = query.subquery(Long.class);
        Root<LinkCollectionJpaEntity> lc = sub.from(LinkCollectionJpaEntity.class);
        sub.select(lc.get("id").get("linkId"))
                .where(cb.equal(lc.get("id").get("linkId"), link.get("id")));
        return sub;
    }

    @Override
    public List<Link> findChangedSince(long ownerId, SyncCursor since, int size) {
        return toDomain(repository.findChangedSince(ownerId, since.updatedAt(), since.id(), Limit.of(size)));
    }

    @Override
    public LinkCounts countActive(long ownerId) {
        CountRow all = repository.countAll(ownerId);
        CountRow unassigned = repository.countUnassigned(ownerId);
        List<CollectionCount> collections = repository.countByCollection(ownerId).stream()
                .map(row -> new CollectionCount(row.collectionId(), new Count(row.totalOrZero(), row.unreadOrZero())))
                .toList();
        return new LinkCounts(
                new Count(all.totalOrZero(), all.unreadOrZero()),
                new Count(unassigned.totalOrZero(), unassigned.unreadOrZero()),
                collections);
    }

    @Override
    public List<Link> search(long ownerId, String keyword, Long cursor, int size) {
        return toDomain(repository.search(
                ownerId, containsPattern(keyword), cursor == null ? Long.MAX_VALUE : cursor, Limit.of(size)));
    }

    /**
     * LIKE 의 와일드카드(%, _)를 글자 그대로 찾도록 '!' 로 이스케이프한다. "100%" 를 검색하면 "100" 만 찾지 않게.
     */
    static String containsPattern(String keyword) {
        String escaped = keyword.toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escaped + "%";
    }

    @Override
    public SavedAndRead countSince(long ownerId, Instant from) {
        WeeklyRow row = repository.countSince(ownerId, from);
        return new SavedAndRead(row.savedOrZero(), row.readOrZero());
    }

    @Override
    public Link save(Link link) {
        LinkJpaEntity saved = repository.save(LinkJpaEntity.from(link));
        replaceMemberships(saved.id(), link);
        return saved.toDomain(link.collectionIds());
    }

    private void replaceMemberships(long linkId, Link link) {
        Set<Long> current = membershipRepository.findIdsByLinkIds(List.of(linkId)).stream()
                .map(LinkCollectionId::collectionId)
                .collect(Collectors.toSet());
        Set<Long> removed = new HashSet<>(current);
        removed.removeAll(link.collectionIds());
        if (!removed.isEmpty()) {
            membershipRepository.deleteByLinkIdAndCollectionIds(linkId, removed);
        }
        List<LinkCollectionJpaEntity> added = link.collectionIds().stream()
                .filter(collectionId -> !current.contains(collectionId))
                .map(collectionId -> new LinkCollectionJpaEntity(linkId, collectionId, link.ownerId(), link.updatedAt()))
                .toList();
        membershipRepository.saveAll(added);
    }

    @Override
    public void removeCollection(long ownerId, long collectionId, Instant now) {
        List<Long> linkIds = membershipRepository.findLinkIds(ownerId, collectionId);
        if (linkIds.isEmpty()) {
            return;
        }
        membershipRepository.deleteByCollection(ownerId, collectionId);
        repository.touch(linkIds, now);
    }

    @Override
    public void deleteAllByOwnerId(long ownerId) {
        membershipRepository.deleteAllByOwnerId(ownerId);   // link_collections.link_id 가 links 를 참조하므로 먼저
        repository.deleteAllByOwnerId(ownerId);
    }

    private Link toDomain(LinkJpaEntity entity) {
        return toDomain(List.of(entity)).getFirst();
    }

    /**
     * 소속을 한 번의 쿼리로 붙인다 (N+1 방지).
     */
    private List<Link> toDomain(List<LinkJpaEntity> entities) {
        if (entities.isEmpty()) {
            return List.of();
        }
        Map<Long, Set<Long>> memberships = membershipRepository
                .findIdsByLinkIds(entities.stream().map(LinkJpaEntity::id).toList()).stream()
                .collect(Collectors.groupingBy(LinkCollectionId::linkId,
                        Collectors.mapping(LinkCollectionId::collectionId, Collectors.toSet())));
        return entities.stream()
                .map(entity -> entity.toDomain(memberships.getOrDefault(entity.id(), Set.of())))
                .toList();
    }
}
