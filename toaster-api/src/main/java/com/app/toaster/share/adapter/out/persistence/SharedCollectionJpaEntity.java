package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.share.domain.SharedCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "shared_collections")
class SharedCollectionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long ownerId;
    private String title;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

    protected SharedCollectionJpaEntity() {
    }

    static SharedCollectionJpaEntity from(SharedCollection c) {
        SharedCollectionJpaEntity entity = new SharedCollectionJpaEntity();
        entity.id = c.id();
        entity.ownerId = c.ownerId();
        entity.title = c.title();
        entity.createdAt = c.createdAt();
        entity.updatedAt = c.updatedAt();
        entity.deletedAt = c.deletedAt();
        return entity;
    }

    SharedCollection toDomain() {
        return new SharedCollection(id, ownerId, title, createdAt, updatedAt, deletedAt);
    }
}
