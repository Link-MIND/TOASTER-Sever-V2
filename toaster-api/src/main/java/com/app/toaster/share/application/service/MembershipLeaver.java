package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.out.InvitePort;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.SharedCollectionPort;
import com.app.toaster.share.domain.Member;
import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.SharedCollection;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * 나가기 / 탈퇴 / 삭제에 공통인 멤버십 정리와 방장 위임.
 */
@Component
class MembershipLeaver {

    private final SharedCollectionPort collectionPort;
    private final MemberPort memberPort;
    private final InvitePort invitePort;

    MembershipLeaver(SharedCollectionPort collectionPort, MemberPort memberPort, InvitePort invitePort) {
        this.collectionPort = collectionPort;
        this.memberPort = memberPort;
        this.invitePort = invitePort;
    }

    void leave(SharedCollection collection, long userId, Instant now) {
        if (collection.ownerId() != userId) {
            memberPort.delete(collection.id(), userId);
            return;
        }
        Optional<Member> successor = memberPort.findAllByCollection(collection.id()).stream()
                .filter(member -> member.userId() != userId)
                .min(Member.BY_SENIORITY);
        if (successor.isEmpty()) {
            delete(collection, now);
            return;
        }
        memberPort.delete(collection.id(), userId);
        memberPort.save(successor.get().withRole(MemberRole.OWNER));
        collectionPort.save(collection.transferTo(successor.get().userId(), now));
    }

    void delete(SharedCollection collection, Instant now) {
        collectionPort.save(collection.delete(now));
        memberPort.deleteAllByCollection(collection.id());
        invitePort.revokeAllActive(collection.id(), now);
    }
}
