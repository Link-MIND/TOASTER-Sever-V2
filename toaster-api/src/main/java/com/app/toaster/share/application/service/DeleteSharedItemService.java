package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.share.application.port.in.DeleteSharedItemUseCase;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedItem;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DeleteSharedItemService implements DeleteSharedItemUseCase {

    private final MemberAccess memberAccess;
    private final SharedItemPort itemPort;
    private final Clock clock;

    DeleteSharedItemService(MemberAccess memberAccess, SharedItemPort itemPort, Clock clock) {
        this.memberAccess = memberAccess;
        this.itemPort = itemPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void delete(long userId, long collectionId, long itemId) {
        var access = memberAccess.require(userId, collectionId);
        SharedItem item = itemPort.findActive(collectionId, itemId)
                .orElseThrow(() -> new BusinessException(ShareErrorCode.ITEM_NOT_FOUND));
        if (!item.canBeDeletedBy(userId, access.member().role())) {
            throw new BusinessException(CommonErrorCode.FORBIDDEN);
        }
        itemPort.save(item.delete(Instant.now(clock)));
    }
}
