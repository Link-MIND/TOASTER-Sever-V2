package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.adapter.in.web.ShareResponses.InviteResponse;
import com.app.toaster.share.adapter.in.web.ShareResponses.MemberResponse;
import com.app.toaster.share.application.port.in.GetSharedCollectionUseCase;
import com.app.toaster.share.application.port.in.GetSharedCollectionUseCase.SharedCollectionDetail;
import com.app.toaster.share.domain.MemberRole;
import java.time.Instant;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 멤버 목록과 (방장에게만) 유효한 초대 링크들.
 */
@RestController
class GetSharedCollectionController {

    private final GetSharedCollectionUseCase getSharedCollectionUseCase;
    private final InviteUrls inviteUrls;

    GetSharedCollectionController(GetSharedCollectionUseCase getSharedCollectionUseCase, InviteUrls inviteUrls) {
        this.getSharedCollectionUseCase = getSharedCollectionUseCase;
        this.inviteUrls = inviteUrls;
    }

    @GetMapping("/api/v1/shared-collections/{collectionId}")
    SharedCollectionDetailResponse get(@CurrentUser AuthUser user, @PathVariable long collectionId) {
        SharedCollectionDetail d = getSharedCollectionUseCase.get(user.userId(), collectionId);
        var c = d.collection();
        return new SharedCollectionDetailResponse(c.id(), c.title(), c.ownerId(), d.myRole(),
                d.members().stream().map(MemberResponse::from).toList(),
                d.invites().stream().map(invite -> InviteResponse.from(invite, inviteUrls)).toList(),
                c.createdAt(), c.updatedAt());
    }

    record SharedCollectionDetailResponse(long id, String title, long ownerId, MemberRole myRole,
                                          List<MemberResponse> members, List<InviteResponse> invites,
                                          Instant createdAt, Instant updatedAt) {
    }
}
