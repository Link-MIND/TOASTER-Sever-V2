package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.GetLinksUseCase;
import com.app.toaster.link.application.port.in.GetLinksUseCase.CollectionFilter;
import com.app.toaster.link.application.port.in.GetLinksUseCase.GetLinksQuery;
import com.app.toaster.link.application.port.in.GetLinksUseCase.LinkPage;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetLinksController {

    private final GetLinksUseCase getLinksUseCase;

    GetLinksController(GetLinksUseCase getLinksUseCase) {
        this.getLinksUseCase = getLinksUseCase;
    }

    /**
     * @param collectionId 이 컬렉션에 담긴 링크만
     * @param unassigned   true 면 어느 컬렉션에도 없는 링크만 (collectionId 와 같이 쓸 수 없다)
     */
    @GetMapping("/api/v1/links")
    LinkPageResponse getLinks(@CurrentUser AuthUser user,
                              @RequestParam(required = false) Long cursor,
                              @RequestParam(defaultValue = "20") int size,
                              @RequestParam(required = false) Boolean read,
                              @RequestParam(required = false) Long collectionId,
                              @RequestParam(defaultValue = "false") boolean unassigned) {
        LinkPage page = getLinksUseCase.getLinks(
                new GetLinksQuery(user.userId(), cursor, size, read, toFilter(collectionId, unassigned)));
        return new LinkPageResponse(page.items().stream().map(LinkResponse::from).toList(), page.nextCursor());
    }

    private static CollectionFilter toFilter(Long collectionId, boolean unassigned) {
        if (collectionId != null && unassigned) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
        if (collectionId != null) {
            return new CollectionFilter.In(collectionId);
        }
        return unassigned ? new CollectionFilter.Unassigned() : new CollectionFilter.Any();
    }

    record LinkPageResponse(List<LinkResponse> items, Long nextCursor) {
    }
}
