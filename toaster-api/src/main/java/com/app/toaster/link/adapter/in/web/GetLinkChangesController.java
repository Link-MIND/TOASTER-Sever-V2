package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.GetLinkChangesUseCase;
import com.app.toaster.link.application.port.in.GetLinkChangesUseCase.LinkChanges;
import com.app.toaster.common.sync.SyncCursor;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 기기 간 동기화용. 삭제된 링크는 deleted=true 톰스톤으로 내려간다.
 */
@RestController
class GetLinkChangesController {

    private final GetLinkChangesUseCase getLinkChangesUseCase;

    GetLinkChangesController(GetLinkChangesUseCase getLinkChangesUseCase) {
        this.getLinkChangesUseCase = getLinkChangesUseCase;
    }

    @GetMapping("/api/v1/links/changes")
    LinkChangesResponse getChanges(@CurrentUser AuthUser user,
                                   @RequestParam(required = false) String since,
                                   @RequestParam(defaultValue = "200") int size) {
        LinkChanges changes = getLinkChangesUseCase.getChanges(user.userId(), SyncCursor.decode(since), size);
        List<LinkChangeResponse> items = changes.items().stream()
                .map(view -> view.link().isDeleted()
                        ? new LinkChangeResponse(view.link().id(), true, null)
                        : new LinkChangeResponse(view.link().id(), false, LinkResponse.from(view)))
                .toList();
        return new LinkChangesResponse(items, changes.nextCursor().encode(), changes.hasMore());
    }

    record LinkChangesResponse(List<LinkChangeResponse> items, String nextCursor, boolean hasMore) {
    }

    record LinkChangeResponse(long id, boolean deleted, LinkResponse link) {
    }
}
