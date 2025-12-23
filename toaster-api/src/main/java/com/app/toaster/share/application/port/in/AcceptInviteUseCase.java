package com.app.toaster.share.application.port.in;

import com.app.toaster.share.domain.MemberRole;

public interface AcceptInviteUseCase {

    /**
     * 이미 멤버면 더 높은 권한일 때만 올려준다 (여러 번 눌러도 안전).
     */
    AcceptedInvite accept(long userId, String token);

    record AcceptedInvite(long collectionId, MemberRole role) {
    }
}
