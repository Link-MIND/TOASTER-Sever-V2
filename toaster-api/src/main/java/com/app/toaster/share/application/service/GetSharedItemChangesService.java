package com.app.toaster.share.application.service;

import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.share.application.port.in.GetSharedItemChangesUseCase;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.domain.SharedItem;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 타는 것은 시간이 지나서 생기는 상태라 변경 피드에 따로 실리지 않는다.
 * 클라이언트는 각 아이템의 burnsAt / firstReadAt 으로 직접 계산한다.
 */
@Service
class GetSharedItemChangesService implements GetSharedItemChangesUseCase {

    private static final int MAX_PAGE_SIZE = 500;

    private final MemberAccess memberAccess;
    private final SharedItemPort itemPort;
    private final SharedItemViewAssembler assembler;
    private final Clock clock;

    GetSharedItemChangesService(MemberAccess memberAccess, SharedItemPort itemPort, SharedItemViewAssembler assembler,
                                Clock clock) {
        this.memberAccess = memberAccess;
        this.itemPort = itemPort;
        this.assembler = assembler;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public SharedItemChanges getChanges(long userId, long collectionId, SyncCursor since, int size) {
        memberAccess.require(userId, collectionId);
        int limit = Math.clamp(size, 1, MAX_PAGE_SIZE);
        List<SharedItem> changed = itemPort.findChangedSince(collectionId, since, limit + 1);
        boolean hasMore = changed.size() > limit;
        List<SharedItem> page = hasMore ? changed.subList(0, limit) : changed;
        SyncCursor next = page.isEmpty() ? since : new SyncCursor(page.getLast().updatedAt(), page.getLast().id());
        return new SharedItemChanges(assembler.assemble(page, userId, Instant.now(clock)), next, hasMore);
    }
}
