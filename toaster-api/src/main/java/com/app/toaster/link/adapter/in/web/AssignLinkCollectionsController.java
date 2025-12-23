package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.AssignLinkCollectionsUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 링크가 담긴 컬렉션을 통째로 바꾼다 (다중 선택 UI 의 "완료"). 같은 요청을 여러 번 보내도 결과가 같다.
 */
@RestController
class AssignLinkCollectionsController {

    private final AssignLinkCollectionsUseCase assignLinkCollectionsUseCase;

    AssignLinkCollectionsController(AssignLinkCollectionsUseCase assignLinkCollectionsUseCase) {
        this.assignLinkCollectionsUseCase = assignLinkCollectionsUseCase;
    }

    @PutMapping("/api/v1/links/{linkId}/collections")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void assign(@CurrentUser AuthUser user, @PathVariable long linkId,
                @Valid @RequestBody AssignLinkCollectionsRequest request) {
        assignLinkCollectionsUseCase.assign(user.userId(), linkId, request.collectionIds());
    }

    record AssignLinkCollectionsRequest(@NotNull @Size(max = 20) Set<@NotNull Long> collectionIds) {
    }
}
