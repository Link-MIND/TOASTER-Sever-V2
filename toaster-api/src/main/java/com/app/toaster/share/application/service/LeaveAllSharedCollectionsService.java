package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.LeaveAllSharedCollectionsUseCase;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.SharedCollectionPort;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.application.port.out.SharedItemReportPort;
import com.app.toaster.share.domain.Member;
import java.time.Clock;
import java.time.Instant;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class LeaveAllSharedCollectionsService implements LeaveAllSharedCollectionsUseCase {

    private final SharedCollectionPort collectionPort;
    private final MemberPort memberPort;
    private final SharedItemPort itemPort;
    private final MembershipLeaver leaver;
    private final SharedItemReportPort reportPort;
    private final Clock clock;

    LeaveAllSharedCollectionsService(SharedCollectionPort collectionPort, MemberPort memberPort,
                                     SharedItemPort itemPort, MembershipLeaver leaver, SharedItemReportPort reportPort,
                                     Clock clock) {
        this.collectionPort = collectionPort;
        this.memberPort = memberPort;
        this.itemPort = itemPort;
        this.leaver = leaver;
        this.reportPort = reportPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void leaveAll(long userId) {
        Instant now = Instant.now(clock);
        var collectionIds = memberPort.findAllByUser(userId).stream()
                .map(Member::collectionId)
                .collect(Collectors.toSet());
        if (!collectionIds.isEmpty()) {
            collectionPort.findAllActiveByIds(collectionIds).forEach(c -> leaver.leave(c, userId, now));
        }
        itemPort.forgetUser(userId, now);
        reportPort.deleteAllByReporter(userId);   // 탈퇴한 사람의 신고 (숨겨진 아이템은 그대로 숨김)
    }
}
