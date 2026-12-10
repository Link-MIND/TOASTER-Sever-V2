package com.app.toaster.collection.application.service;

import com.app.toaster.collection.application.port.in.ReorderCollectionsUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.collection.domain.CollectionErrorCode;
import com.app.toaster.common.error.BusinessException;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ReorderCollectionsService implements ReorderCollectionsUseCase {

    private final CollectionPort collectionPort;
    private final Clock clock;

    ReorderCollectionsService(CollectionPort collectionPort, Clock clock) {
        this.collectionPort = collectionPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void reorder(long ownerId, List<Long> orderedIds) {
        Map<Long, Collection> active = collectionPort.findAllActive(ownerId).stream()
                .collect(Collectors.toMap(Collection::id, Function.identity()));
        if (orderedIds.size() != active.size() || !active.keySet().equals(new HashSet<>(orderedIds))) {
            throw new BusinessException(CollectionErrorCode.INVALID_ORDER);
        }
        Instant now = Instant.now(clock);
        for (int i = 0; i < orderedIds.size(); i++) {
            Collection collection = active.get(orderedIds.get(i));
            Collection moved = collection.moveTo(i, now);
            if (moved != collection) {
                collectionPort.save(moved);
            }
        }
    }
}
