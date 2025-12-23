package com.app.toaster.collection.application.service;

import com.app.toaster.collection.application.port.in.CreateCollectionUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.application.port.out.CollectionQuotaPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.collection.domain.CollectionErrorCode;
import com.app.toaster.common.error.BusinessException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CreateCollectionService implements CreateCollectionUseCase {

    private final CollectionPort collectionPort;
    private final CollectionQuotaPort quotaPort;
    private final Clock clock;

    CreateCollectionService(CollectionPort collectionPort, CollectionQuotaPort quotaPort, Clock clock) {
        this.collectionPort = collectionPort;
        this.quotaPort = quotaPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Collection create(long ownerId, String title) {
        String normalized = Collection.normalizeTitle(title);
        List<Collection> existing = collectionPort.findAllActive(ownerId);
        if (existing.size() >= Collection.limitWith(quotaPort.bonusOf(ownerId))) {
            throw new BusinessException(CollectionErrorCode.COLLECTION_LIMIT_EXCEEDED);
        }
        if (existing.stream().anyMatch(c -> c.title().equals(normalized))) {
            throw new BusinessException(CollectionErrorCode.DUPLICATED_TITLE);
        }
        int nextSortOrder = existing.stream().mapToInt(Collection::sortOrder).max().orElse(-1) + 1;
        return collectionPort.save(Collection.create(ownerId, normalized, nextSortOrder, Instant.now(clock)));
    }
}
