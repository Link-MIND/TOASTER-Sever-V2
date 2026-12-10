package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.common.url.LinkUrl;
import com.app.toaster.share.domain.SharedItem;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "shared_items")
class SharedItemJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long collectionId;
    private String url;
    /** 삭제된 아이템은 NULL — 같은 URL 을 다시 올릴 수 있게 UNIQUE 제약에서 빠진다. */
    private String activeUrlHash;
    private String title;
    private Long addedBy;
    private Instant addedAt;
    private Instant burnsAt;
    private Instant firstReadAt;
    private Instant updatedAt;
    private Instant deletedAt;

    protected SharedItemJpaEntity() {
    }

    static SharedItemJpaEntity from(SharedItem item) {
        SharedItemJpaEntity entity = new SharedItemJpaEntity();
        entity.id = item.id();
        entity.collectionId = item.collectionId();
        entity.url = item.url().value();
        entity.activeUrlHash = item.isDeleted() ? null : item.url().hash();
        entity.title = item.title();
        entity.addedBy = item.addedBy();
        entity.addedAt = item.addedAt();
        entity.burnsAt = item.burnsAt();
        entity.firstReadAt = item.firstReadAt();
        entity.updatedAt = item.updatedAt();
        entity.deletedAt = item.deletedAt();
        return entity;
    }

    SharedItem toDomain() {
        return new SharedItem(id, collectionId, new LinkUrl(url), title, addedBy, addedAt, burnsAt, firstReadAt,
                updatedAt, deletedAt);
    }
}
