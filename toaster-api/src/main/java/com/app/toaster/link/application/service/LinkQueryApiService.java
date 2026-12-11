package com.app.toaster.link.application.service;

import com.app.toaster.link.LinkQueryApi;
import com.app.toaster.link.application.port.out.LinkPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
class LinkQueryApiService implements LinkQueryApi {

    private final LinkPort linkPort;

    LinkQueryApiService(LinkPort linkPort) {
        this.linkPort = linkPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OwnedLink> findOwnedActive(long ownerId, Collection<Long> linkIds) {
        if (linkIds.isEmpty()) {
            return List.of();
        }
        return linkPort.findActiveByIds(ownerId, linkIds).stream()
                .map(link -> new OwnedLink(link.id(), link.url().value(), link.title()))
                .toList();
    }
}
