package com.app.toaster.share.application.port.in;

import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.SharedCollection;
import java.util.List;

public interface GetSharedCollectionUseCase {

    SharedCollectionDetail get(long userId, long collectionId);

    /**
     * @param invites 방장에게만 채워진다 (유효한 초대 링크들)
     */
    record SharedCollectionDetail(SharedCollection collection, MemberRole myRole, List<MemberView> members,
                                  List<Invite> invites) {
    }
}
