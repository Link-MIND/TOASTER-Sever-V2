package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.SharedToastRewardApi;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedItem;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SharedToastRewardApiService implements SharedToastRewardApi {

    private final MemberAccess memberAccess;
    private final SharedItemPort itemPort;
    private final Clock clock;

    SharedToastRewardApiService(MemberAccess memberAccess, SharedItemPort itemPort, Clock clock) {
        this.memberAccess = memberAccess;
        this.itemPort = itemPort;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public ToastState state(long userId, long collectionId, long itemId) {
        SharedItem item = find(userId, collectionId, itemId);
        if (item.isSaved()) {
            return ToastState.SAVED;
        }
        return item.isBurnt(Instant.now(clock)) ? ToastState.BURNT : ToastState.TOASTING;
    }

    @Override
    @Transactional
    public boolean keepAlive(long userId, long collectionId, long itemId) {
        SharedItem item = find(userId, collectionId, itemId);
        SharedItem kept = item.keepAlive(Instant.now(clock));
        if (kept == item) {
            return false;
        }
        itemPort.save(kept);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public ToastLink toastLink(long userId, long collectionId, long itemId) {
        SharedItem item = find(userId, collectionId, itemId);
        return new ToastLink(item.url().value(), item.title());
    }

    private SharedItem find(long userId, long collectionId, long itemId) {
        memberAccess.require(userId, collectionId);
        return itemPort.findActive(collectionId, itemId)
                .orElseThrow(() -> new BusinessException(ShareErrorCode.ITEM_NOT_FOUND));
    }
}
