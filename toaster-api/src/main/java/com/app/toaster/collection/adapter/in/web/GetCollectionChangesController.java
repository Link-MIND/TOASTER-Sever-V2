package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.application.port.in.GetCollectionChangesUseCase;
import com.app.toaster.collection.application.port.in.GetCollectionChangesUseCase.CollectionChanges;
import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 기기 간 동기화용. 삭제된 컬렉션은 deleted=true 톰스톤으로 내려간다.
 */
@RestController
class GetCollectionChangesController {

    private final GetCollectionChangesUseCase getCollectionChangesUseCase;

    GetCollectionChangesController(GetCollectionChangesUseCase getCollectionChangesUseCase) {
        this.getCollectionChangesUseCase = getCollectionChangesUseCase;
    }

    @GetMapping("/api/v1/collections/changes")
    CollectionChangesResponse getChanges(@CurrentUser AuthUser user,
                                         @RequestParam(required = false) String since,
                                         @RequestParam(defaultValue = "200") int size) {
        CollectionChanges changes = getCollectionChangesUseCase.getChanges(user.userId(), SyncCursor.decode(since), size);
        List<CollectionChangeResponse> items = changes.items().stream()
                .map(c -> c.isDeleted()
                        ? new CollectionChangeResponse(c.id(), true, null)
                        : new CollectionChangeResponse(c.id(), false, CollectionResponse.from(c)))
                .toList();
        return new CollectionChangesResponse(items, changes.nextCursor().encode(), changes.hasMore());
    }

    record CollectionChangesResponse(List<CollectionChangeResponse> items, String nextCursor, boolean hasMore) {
    }

    record CollectionChangeResponse(long id, boolean deleted, CollectionResponse collection) {
    }
}
