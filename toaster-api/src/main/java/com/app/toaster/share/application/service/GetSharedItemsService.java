package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.GetSharedItemsUseCase;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.domain.SharedItem;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetSharedItemsService implements GetSharedItemsUseCase {

    private static final int MAX_PAGE_SIZE = 100;

    private final MemberAccess memberAccess;
    private final SharedItemPort itemPort;
    private final SharedItemViewAssembler assembler;
    private final Clock clock;

    GetSharedItemsService(MemberAccess memberAccess, SharedItemPort itemPort, SharedItemViewAssembler assembler,
                          Clock clock) {
        this.memberAccess = memberAccess;
        this.itemPort = itemPort;
        this.assembler = assembler;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public SharedItemPage getItems(long userId, long collectionId, Long cursor, int size, boolean burnt) {
        memberAccess.require(userId, collectionId);
        Instant now = Instant.now(clock);
        int limit = Math.clamp(size, 1, MAX_PAGE_SIZE);
        List<SharedItem> items = itemPort.findPage(collectionId, cursor, limit + 1, burnt, now);
        boolean hasNext = items.size() > limit;
        List<SharedItem> page = hasNext ? items.subList(0, limit) : items;
        return new SharedItemPage(assembler.assemble(page, userId, now), hasNext ? page.getLast().id() : null);
    }
}
