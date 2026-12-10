package com.app.toaster.share.adapter.out.persistence;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import org.springframework.data.domain.Persistable;

/**
 * 넣기만 하는 읽음 기록. id 를 직접 지정하므로 Persistable 로 merge 대신 INSERT 하게 한다.
 */
@Entity
@Table(name = "shared_item_reads")
class SharedItemReadJpaEntity implements Persistable<SharedItemReadId> {

    @EmbeddedId
    private SharedItemReadId id;
    private Instant readAt;

    protected SharedItemReadJpaEntity() {
    }

    SharedItemReadJpaEntity(long itemId, long userId, Instant readAt) {
        this.id = new SharedItemReadId(itemId, userId);
        this.readAt = readAt;
    }

    @Override
    public SharedItemReadId getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return true;
    }
}
