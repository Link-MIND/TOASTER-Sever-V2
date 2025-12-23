package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.application.port.in.RemoveSharedMemberUseCase;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.domain.ShareErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RemoveSharedMemberService implements RemoveSharedMemberUseCase {

    private final MemberAccess memberAccess;
    private final MemberPort memberPort;

    RemoveSharedMemberService(MemberAccess memberAccess, MemberPort memberPort) {
        this.memberAccess = memberAccess;
        this.memberPort = memberPort;
    }

    @Override
    @Transactional
    public void remove(long ownerId, long collectionId, long memberUserId) {
        memberAccess.requireOwner(ownerId, collectionId);
        if (memberUserId == ownerId) {
            throw new BusinessException(ShareErrorCode.CANNOT_REMOVE_OWNER);
        }
        memberPort.find(collectionId, memberUserId)
                .orElseThrow(() -> new BusinessException(ShareErrorCode.MEMBER_NOT_FOUND));
        memberPort.delete(collectionId, memberUserId);
    }
}
