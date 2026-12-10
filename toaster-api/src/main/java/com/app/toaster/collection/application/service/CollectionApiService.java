package com.app.toaster.collection.application.service;

import com.app.toaster.collection.CollectionApi;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.application.port.out.CollectionQuotaPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.collection.domain.CollectionErrorCode;
import com.app.toaster.common.error.BusinessException;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CollectionApiService implements CollectionApi {

    private final CollectionPort collectionPort;
    private final CollectionQuotaPort quotaPort;
    private final Clock clock;

    CollectionApiService(CollectionPort collectionPort, CollectionQuotaPort quotaPort, Clock clock) {
        this.collectionPort = collectionPort;
        this.quotaPort = quotaPort;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> findOwnedActiveIds(long ownerId, Set<Long> ids) {
        return ids.isEmpty() ? Set.of() : collectionPort.findActiveIds(ownerId, ids);
    }

    @Override
    @Transactional(readOnly = true)
    public Quota quota(long ownerId) {
        return new Quota(collectionPort.findAllActive(ownerId).size(),
                Collection.limitWith(quotaPort.bonusOf(ownerId)), Collection.MAX_PER_USER);
    }

    @Override
    @Transactional
    public Quota grantRewardSlots(long ownerId) {
        int bonus = quotaPort.bonusOf(ownerId);
        if (Collection.limitWith(bonus) >= Collection.MAX_PER_USER) {
            throw new BusinessException(CollectionErrorCode.COLLECTION_LIMIT_EXCEEDED);
        }
        // 최대 한도까지만 늘린다 (예: 190 → 200 이면 10칸이 아니라 남은 만큼)
        int slots = Math.min(Collection.SLOTS_PER_REWARD, Collection.MAX_PER_USER - Collection.limitWith(bonus));
        quotaPort.addBonus(ownerId, slots, Instant.now(clock));
        return quota(ownerId);
    }
}
