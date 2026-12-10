package com.app.toaster.link.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.link.application.port.in.AssignLinkCollectionsUseCase;
import com.app.toaster.link.application.port.out.CollectionOwnershipPort;
import com.app.toaster.link.application.port.out.LinkPort;
import com.app.toaster.link.domain.Link;
import com.app.toaster.link.domain.LinkErrorCode;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AssignLinkCollectionsService implements AssignLinkCollectionsUseCase {

    private final LinkPort linkPort;
    private final CollectionOwnershipPort collectionOwnershipPort;
    private final Clock clock;

    AssignLinkCollectionsService(LinkPort linkPort, CollectionOwnershipPort collectionOwnershipPort, Clock clock) {
        this.linkPort = linkPort;
        this.collectionOwnershipPort = collectionOwnershipPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void assign(long ownerId, long linkId, Set<Long> collectionIds) {
        Link link = linkPort.findActive(ownerId, linkId)
                .orElseThrow(() -> new BusinessException(LinkErrorCode.LINK_NOT_FOUND));
        if (!collectionOwnershipPort.ownsAll(ownerId, collectionIds)) {
            throw new BusinessException(LinkErrorCode.COLLECTION_NOT_FOUND);
        }
        Link assigned = link.assignTo(collectionIds, Instant.now(clock));
        if (assigned != link) {
            linkPort.save(assigned);
        }
    }
}
