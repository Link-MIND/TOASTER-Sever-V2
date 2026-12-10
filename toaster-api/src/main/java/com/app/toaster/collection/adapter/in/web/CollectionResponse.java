package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.domain.Collection;
import java.time.Instant;

record CollectionResponse(
        long id,
        String title,
        int sortOrder,
        Instant lastOpenedAt,
        Instant createdAt,
        Instant updatedAt
) {

    static CollectionResponse from(Collection c) {
        return new CollectionResponse(c.id(), c.title(), c.sortOrder(), c.lastOpenedAt(), c.createdAt(), c.updatedAt());
    }
}
