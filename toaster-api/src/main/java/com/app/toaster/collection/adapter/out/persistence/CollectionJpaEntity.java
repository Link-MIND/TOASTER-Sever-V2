package com.app.toaster.collection.adapter.out.persistence;

import com.app.toaster.collection.domain.Collection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "collections")
class CollectionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long ownerId;
    private String title;
    /** 삭제된 컬렉션은 NULL — 같은 이름을 다시 쓸 수 있게 UNIQUE 제약에서 빠진다. */
    private String activeTitle;
    private int sortOrder;
    private Instant lastOpenedAt;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

    protected CollectionJpaEntity() {
    }

    static CollectionJpaEntity from(Collection collection) {
        CollectionJpaEntity entity = new CollectionJpaEntity();
        entity.id = collection.id();
        entity.ownerId = collection.ownerId();
        entity.title = collection.title();
        entity.activeTitle = collection.isDeleted() ? null : collection.title();
        entity.sortOrder = collection.sortOrder();
        entity.lastOpenedAt = collection.lastOpenedAt();
        entity.createdAt = collection.createdAt();
        entity.updatedAt = collection.updatedAt();
        entity.deletedAt = collection.deletedAt();
        return entity;
    }

    Collection toDomain() {
        return new Collection(id, ownerId, title, sortOrder, lastOpenedAt, createdAt, updatedAt, deletedAt);
    }
}
