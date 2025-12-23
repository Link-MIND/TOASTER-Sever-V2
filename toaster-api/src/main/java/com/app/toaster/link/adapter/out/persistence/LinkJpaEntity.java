package com.app.toaster.link.adapter.out.persistence;

import com.app.toaster.link.domain.Link;
import com.app.toaster.common.url.LinkUrl;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Set;

@Entity
@Table(name = "links")
class LinkJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long ownerId;
    private String url;
    /** 삭제된 링크는 NULL — 같은 URL 을 다시 저장할 수 있게 UNIQUE 제약에서 빠진다. */
    private String activeUrlHash;
    private String title;
    private Instant readAt;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

    protected LinkJpaEntity() {
    }

    static LinkJpaEntity from(Link link) {
        LinkJpaEntity entity = new LinkJpaEntity();
        entity.id = link.id();
        entity.ownerId = link.ownerId();
        entity.url = link.url().value();
        entity.activeUrlHash = link.isDeleted() ? null : link.url().hash();
        entity.title = link.title();
        entity.readAt = link.readAt();
        entity.createdAt = link.createdAt();
        entity.updatedAt = link.updatedAt();
        entity.deletedAt = link.deletedAt();
        return entity;
    }

    Long id() {
        return id;
    }

    Link toDomain(Set<Long> collectionIds) {
        return new Link(id, ownerId, new LinkUrl(url), title, collectionIds, readAt, createdAt, updatedAt, deletedAt);
    }
}
