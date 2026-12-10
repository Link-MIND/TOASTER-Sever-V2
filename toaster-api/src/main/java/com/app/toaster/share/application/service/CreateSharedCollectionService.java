package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.CreateSharedCollectionUseCase;
import com.app.toaster.share.application.port.in.SharedCollectionSummary;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.SharedCollectionPort;
import com.app.toaster.share.domain.Member;
import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.SharedCollection;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CreateSharedCollectionService implements CreateSharedCollectionUseCase {

    private final SharedCollectionPort collectionPort;
    private final MemberPort memberPort;
    private final SpreadGuard spreadGuard;
    private final Clock clock;

    CreateSharedCollectionService(SharedCollectionPort collectionPort, MemberPort memberPort, SpreadGuard spreadGuard,
                                  Clock clock) {
        this.collectionPort = collectionPort;
        this.memberPort = memberPort;
        this.spreadGuard = spreadGuard;
        this.clock = clock;
    }

    @Override
    @Transactional
    public SharedCollectionSummary create(long userId, String title) {
        spreadGuard.requireSocialAccount(userId);
        Instant now = Instant.now(clock);
        SharedCollection saved = collectionPort.save(SharedCollection.create(userId, title, now));
        memberPort.save(Member.owner(saved.id(), userId, now));
        return new SharedCollectionSummary(saved, MemberRole.OWNER, 1);
    }
}
