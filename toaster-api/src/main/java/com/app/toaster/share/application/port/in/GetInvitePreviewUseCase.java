package com.app.toaster.share.application.port.in;

import com.app.toaster.share.domain.MemberRole;

/**
 * 로그인 없이 호출된다 (초대 링크를 처음 연 사람).
 */
public interface GetInvitePreviewUseCase {

    InvitePreview preview(String token);

    record InvitePreview(String collectionTitle, String ownerNickname, int memberCount, long itemCount,
                         MemberRole role) {
    }
}
