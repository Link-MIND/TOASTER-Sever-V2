package com.app.toaster.share.application.port.in;

import com.app.toaster.common.sync.SyncCursor;
import java.util.List;

public interface GetSharedItemChangesUseCase {

    SharedItemChanges getChanges(long userId, long collectionId, SyncCursor since, int size);

    record SharedItemChanges(List<SharedItemView> items, SyncCursor nextCursor, boolean hasMore) {
    }
}
