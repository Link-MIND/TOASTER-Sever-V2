package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.adapter.in.web.ShareResponses.InviteResponse;
import com.app.toaster.share.application.port.in.CreateInviteUseCase;
import com.app.toaster.share.domain.MemberRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 카카오톡 / X 로 보낼 초대 링크를 만든다. 같은 권한의 기존 링크는 무효가 된다.
 */
@RestController
class CreateInviteController {

    private final CreateInviteUseCase createInviteUseCase;
    private final InviteUrls inviteUrls;

    CreateInviteController(CreateInviteUseCase createInviteUseCase, InviteUrls inviteUrls) {
        this.createInviteUseCase = createInviteUseCase;
        this.inviteUrls = inviteUrls;
    }

    @PostMapping("/api/v1/shared-collections/{collectionId}/invites")
    @ResponseStatus(HttpStatus.CREATED)
    InviteResponse create(@CurrentUser AuthUser user, @PathVariable long collectionId,
                          @Valid @RequestBody CreateInviteRequest request) {
        return InviteResponse.from(createInviteUseCase.create(user.userId(), collectionId, request.role()), inviteUrls);
    }

    /**
     * @param role EDITOR(링크 추가 가능) 또는 VIEWER(보기만)
     */
    record CreateInviteRequest(@NotNull MemberRole role) {
    }
}
