package com.app.toaster.link.application.service;

import com.app.toaster.link.application.port.in.GetLinkCountsUseCase;
import com.app.toaster.link.application.port.out.LinkPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetLinkCountsService implements GetLinkCountsUseCase {

    private final LinkPort linkPort;

    GetLinkCountsService(LinkPort linkPort) {
        this.linkPort = linkPort;
    }

    @Override
    @Transactional(readOnly = true)
    public LinkCounts getCounts(long ownerId) {
        return linkPort.countActive(ownerId);
    }
}
