package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.SharedCollectionPort;
import com.app.toaster.share.domain.Member;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedCollection;
import org.springframework.stereotype.Component;

/**
 * 공용 컬렉션 접근 검사. 멤버가 아니면 존재 자체를 숨기고(404), 멤버지만 권한이 없으면 403.
 */
@Component
class MemberAccess {

    private final SharedCollectionPort collectionPort;
    private final MemberPort memberPort;

    MemberAccess(SharedCollectionPort collectionPort, MemberPort memberPort) {
        this.collectionPort = collectionPort;
        this.memberPort = memberPort;
    }

    Access require(long userId, long collectionId) {
        SharedCollection collection = collectionPort.findActive(collectionId)
                .orElseThrow(() -> new BusinessException(ShareErrorCode.SHARED_COLLECTION_NOT_FOUND));
        Member member = memberPort.find(collectionId, userId)
                .orElseThrow(() -> new BusinessException(ShareErrorCode.SHARED_COLLECTION_NOT_FOUND));
        return new Access(collection, member);
    }

    Access requireOwner(long userId, long collectionId) {
        Access access = require(userId, collectionId);
        if (!access.member().role().canManage()) {
            throw new BusinessException(CommonErrorCode.FORBIDDEN);
        }
        return access;
    }

    Access requireEditor(long userId, long collectionId) {
        Access access = require(userId, collectionId);
        if (!access.member().role().canAddItems()) {
            throw new BusinessException(CommonErrorCode.FORBIDDEN);
        }
        return access;
    }

    record Access(SharedCollection collection, Member member) {
    }
}
