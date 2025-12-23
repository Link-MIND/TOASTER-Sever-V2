package com.app.toaster.link.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.link.application.port.in.ChangeLinkReadStatusUseCase;
import com.app.toaster.link.application.port.out.LinkPort;
import com.app.toaster.link.domain.Link;
import com.app.toaster.link.domain.LinkErrorCode;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ChangeLinkReadStatusService implements ChangeLinkReadStatusUseCase {

    private final LinkPort linkPort;
    private final Clock clock;

    ChangeLinkReadStatusService(LinkPort linkPort, Clock clock) {
        this.linkPort = linkPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void changeReadStatus(long ownerId, long linkId, boolean read) {
        Link link = linkPort.findActive(ownerId, linkId)
                .orElseThrow(() -> new BusinessException(LinkErrorCode.LINK_NOT_FOUND));
        Instant now = Instant.now(clock);
        Link changed = read ? link.markRead(now) : link.markUnread(now);
        if (changed != link) {
            linkPort.save(changed);
        }
    }
}
