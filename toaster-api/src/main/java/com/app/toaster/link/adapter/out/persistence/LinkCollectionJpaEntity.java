package com.app.toaster.link.adapter.out.persistence;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import org.springframework.data.domain.Persistable;

/**
 * 링크 ↔ 컬렉션 소속. 수정하지 않고 넣고 지우기만 한다.
 * id 를 직접 지정하므로 Persistable 로 항상 "새 엔티티" 라고 알려 merge 대신 persist(INSERT) 되게 한다.
 */
@Entity
@Table(name = "link_collections")
class LinkCollectionJpaEntity implements Persistable<LinkCollectionId> {

    @EmbeddedId
    private LinkCollectionId id;
    private Long ownerId;
    private Instant addedAt;

    protected LinkCollectionJpaEntity() {
    }

    LinkCollectionJpaEntity(long linkId, long collectionId, long ownerId, Instant addedAt) {
        this.id = new LinkCollectionId(linkId, collectionId);
        this.ownerId = ownerId;
        this.addedAt = addedAt;
    }

    @Override
    public LinkCollectionId getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return true;
    }
}
