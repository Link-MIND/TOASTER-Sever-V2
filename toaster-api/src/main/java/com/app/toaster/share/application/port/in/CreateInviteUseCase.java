package com.app.toaster.share.application.port.in;

import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.MemberRole;

public interface CreateInviteUseCase {

    /**
     * 방장만. 같은 권한의 기존 초대 링크는 무효가 된다 (권한별로 유효한 링크는 하나).
     */
    Invite create(long userId, long collectionId, MemberRole role);
}
