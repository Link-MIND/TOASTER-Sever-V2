package com.app.toaster.link.application.port.in;

import com.app.toaster.common.sync.SyncCursor;
import java.util.List;

/**
 * 기기 간 동기화. 마지막으로 받은 커서 이후 바뀐 링크(삭제 포함)를 순서대로 돌려준다.
 * 클라이언트는 hasMore 가 false 가 될 때까지 nextCursor 로 반복 호출한 뒤 nextCursor 를 저장해 둔다.
 */
public interface GetLinkChangesUseCase {

    LinkChanges getChanges(long ownerId, SyncCursor since, int size);

    record LinkChanges(List<LinkView> items, SyncCursor nextCursor, boolean hasMore) {
    }
}
