package com.app.toaster.link.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.link.application.port.in.RenameLinkUseCase;
import com.app.toaster.link.application.port.out.LinkPort;
import com.app.toaster.link.domain.Link;
import com.app.toaster.link.domain.LinkErrorCode;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RenameLinkService implements RenameLinkUseCase {

    private final LinkPort linkPort;
    private final Clock clock;

    RenameLinkService(LinkPort linkPort, Clock clock) {
        this.linkPort = linkPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void rename(long ownerId, long linkId, String title) {
        Link link = linkPort.findActive(ownerId, linkId)
                .orElseThrow(() -> new BusinessException(LinkErrorCode.LINK_NOT_FOUND));
        linkPort.save(link.rename(title, Instant.now(clock)));
    }
}
