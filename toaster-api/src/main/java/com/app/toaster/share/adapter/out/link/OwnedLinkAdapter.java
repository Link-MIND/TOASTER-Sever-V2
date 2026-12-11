package com.app.toaster.share.adapter.out.link;

import com.app.toaster.link.LinkQueryApi;
import com.app.toaster.share.application.port.out.OwnedLinkPort;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
class OwnedLinkAdapter implements OwnedLinkPort {

    private final LinkQueryApi linkQueryApi;

    OwnedLinkAdapter(LinkQueryApi linkQueryApi) {
        this.linkQueryApi = linkQueryApi;
    }

    @Override
    public List<OwnedLink> findOwnedActive(long userId, Collection<Long> linkIds) {
        return linkQueryApi.findOwnedActive(userId, linkIds).stream()
                .map(link -> new OwnedLink(link.id(), link.url(), link.title()))
                .toList();
    }
}
