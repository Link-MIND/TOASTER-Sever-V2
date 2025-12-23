package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.share.adapter.in.web.ShareResponses.SharedItemResponse;
import com.app.toaster.share.application.port.in.GetSharedItemChangesUseCase;
import com.app.toaster.share.application.port.in.GetSharedItemChangesUseCase.SharedItemChanges;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 기기 간 동기화용. 삭제된 아이템은 deleted=true 톰스톤. 타는 것은 시간 경과라 피드에 실리지 않으니
 * 클라이언트가 burnsAt / saved 로 계산한다.
 */
@RestController
class GetSharedItemChangesController {

    private final GetSharedItemChangesUseCase getSharedItemChangesUseCase;

    GetSharedItemChangesController(GetSharedItemChangesUseCase getSharedItemChangesUseCase) {
        this.getSharedItemChangesUseCase = getSharedItemChangesUseCase;
    }

    @GetMapping("/api/v1/shared-collections/{collectionId}/items/changes")
    ItemChangesResponse getChanges(@CurrentUser AuthUser user, @PathVariable long collectionId,
                                   @RequestParam(required = false) String since,
                                   @RequestParam(defaultValue = "200") int size) {
        SharedItemChanges changes = getSharedItemChangesUseCase.getChanges(
                user.userId(), collectionId, SyncCursor.decode(since), size);
        List<ItemChangeResponse> items = changes.items().stream()
                .map(view -> view.item().isDeleted()
                        ? new ItemChangeResponse(view.item().id(), true, null)
                        : new ItemChangeResponse(view.item().id(), false, SharedItemResponse.from(view)))
                .toList();
        return new ItemChangesResponse(items, changes.nextCursor().encode(), changes.hasMore());
    }

    record ItemChangesResponse(List<ItemChangeResponse> items, String nextCursor, boolean hasMore) {
    }

    record ItemChangeResponse(long id, boolean deleted, SharedItemResponse item) {
    }
}
