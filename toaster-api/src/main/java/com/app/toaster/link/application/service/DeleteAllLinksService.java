package com.app.toaster.link.application.service;

import com.app.toaster.link.application.port.in.DeleteAllLinksUseCase;
import com.app.toaster.link.application.port.out.LinkPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DeleteAllLinksService implements DeleteAllLinksUseCase {

    private final LinkPort linkPort;

    DeleteAllLinksService(LinkPort linkPort) {
        this.linkPort = linkPort;
    }

    @Override
    @Transactional
    public void deleteAllOf(long ownerId) {
        linkPort.deleteAllByOwnerId(ownerId);
    }
}
