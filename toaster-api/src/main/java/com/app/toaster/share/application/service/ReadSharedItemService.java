package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.application.port.in.ReadSharedItemUseCase;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedItem;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ReadSharedItemService implements ReadSharedItemUseCase {

    private final MemberAccess memberAccess;
    private final SharedItemPort itemPort;
    private final Clock clock;

    ReadSharedItemService(MemberAccess memberAccess, SharedItemPort itemPort, Clock clock) {
        this.memberAccess = memberAccess;
        this.itemPort = itemPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void read(long userId, long collectionId, long itemId) {
        memberAccess.require(userId, collectionId);
        SharedItem item = itemPort.findActive(collectionId, itemId)
                .orElseThrow(() -> new BusinessException(ShareErrorCode.ITEM_NOT_FOUND));
        Instant now = Instant.now(clock);
        itemPort.recordRead(itemId, userId, now);
        SharedItem read = item.readBy(userId, now);
        if (read != item) {
            itemPort.save(read);
        }
    }
}
