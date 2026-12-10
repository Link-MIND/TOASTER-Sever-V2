package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.url.LinkUrl;
import com.app.toaster.share.application.port.in.AddSharedItemUseCase;
import com.app.toaster.share.application.port.in.SharedItemView;
import com.app.toaster.share.application.port.out.ItemPreviewPort;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedCollection;
import com.app.toaster.share.domain.SharedItem;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AddSharedItemService implements AddSharedItemUseCase {

    private final MemberAccess memberAccess;
    private final SharedItemPort itemPort;
    private final ItemPreviewPort previewPort;
    private final SharedItemViewAssembler assembler;
    private final SpreadGuard spreadGuard;
    private final Clock clock;

    AddSharedItemService(MemberAccess memberAccess, SharedItemPort itemPort, ItemPreviewPort previewPort,
                         SharedItemViewAssembler assembler, SpreadGuard spreadGuard, Clock clock) {
        this.memberAccess = memberAccess;
        this.itemPort = itemPort;
        this.previewPort = previewPort;
        this.assembler = assembler;
        this.spreadGuard = spreadGuard;
        this.clock = clock;
    }

    @Override
    @Transactional
    public SharedItemView add(long userId, long collectionId, String rawUrl, String title) {
        memberAccess.requireEditor(userId, collectionId);
        LinkUrl url = new LinkUrl(rawUrl);   // 잘못된 주소는 횟수에 넣지 않는다
        spreadGuard.acquireItemAdd(userId);
        Instant now = Instant.now(clock);
        SharedItem item = itemPort.findActiveByUrlHash(collectionId, url.hash())
                .map(existing -> {
                    SharedItem rekindled = existing.rekindle(now);
                    return rekindled == existing ? existing : itemPort.save(rekindled);
                })
                .orElseGet(() -> {
                    if (itemPort.countActive(collectionId) >= SharedCollection.MAX_ITEMS) {
                        throw new BusinessException(ShareErrorCode.ITEM_LIMIT_EXCEEDED);
                    }
                    SharedItem saved = itemPort.save(SharedItem.add(collectionId, url, title, userId, now));
                    previewPort.requestRefresh(url.value());
                    return saved;
                });
        return assembler.assemble(item, userId, now);
    }
}
